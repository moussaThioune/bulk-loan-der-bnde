package com.galsendevs.fichetransmissionservice.services;

import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.dto.der.CreateCompteRequestDTO;
import com.galsendevs.fichetransmissionservice.entite.loan.LoanDeposit;
import com.galsendevs.fichetransmissionservice.entite.loan.LoanInsurance;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeDeposit;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeInsurance;
import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.DepositType;
import com.galsendevs.fichetransmissionservice.enums.InsuranceFormula;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.LoanDepositRepository;
import com.galsendevs.fichetransmissionservice.repository.LoanInssuranceRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.LoanTypeDepositRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.LoanTypeInsuranceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanProcessService {

    private final LoanTypeInsuranceRepository loanTypeInsuranceRepository;
    private final TransmissionFileRepository transmissionFileRepository;
    private final LoanInssuranceRepository loanInssuranceRepository;
    private LoanTypeDepositRepository loanTypeDepositRepository;
    private LoanDepositRepository loanDepositRepository;
    private final SibClient sibClient;

    //1- Vérification et reservation de fonds pour les deposits et les assurances (indProvision = true)
    public TransmissionFile checkDeposit(TransmissionFile transmissionFile){
        try {
            //Sortir si la provision est déjà vérifiée
            if(transmissionFile.getIndProvision()){
                return transmissionFile;
            }

            //Calcul montant total des déposits
            BigDecimal depositClientAmount = BigDecimal.ZERO;
            List<LoanTypeDeposit> loanTypeDepositList = loanTypeDepositRepository.findAllByCreditType(transmissionFile.getLoanType());
            if(!loanTypeDepositList.isEmpty()) {
                for(LoanTypeDeposit loanTypeDeposit : loanTypeDepositList) {
                    //Selectionner que les déposits que le client doit faire
                    if (loanTypeDeposit.getDepositAccount().getType().equals(DepositType.CLIENT)){
                        depositClientAmount.add(transmissionFile.getAmountAwarded().multiply(loanTypeDeposit.getDepositAccount().getRate()).divide(new BigDecimal("100"), 0, RoundingMode.HALF_DOWN));
                    }
                }
            }

            //Calcul montant total de l'assurance
            List<LoanTypeInsurance> loanTypeInsuranceList = loanTypeInsuranceRepository.findAllByCreditType(transmissionFile.getLoanType());
            List<Insurance> insuranceList = new ArrayList<>();
            for (LoanTypeInsurance loanTypeInsurance : loanTypeInsuranceList) {
                insuranceList.add(loanTypeInsurance.getInsurance());
            }
            BigDecimal insuranceTotalAmount = BigDecimal.ZERO;
            for (Insurance insurance : insuranceList) {
                insuranceTotalAmount.add(getInsuranceAmount(insurance, transmissionFile.getAmountAwarded()));
            }

            BigDecimal amountToReserved = depositClientAmount.add(insuranceTotalAmount);
            if(amountToReserved.compareTo(BigDecimal.ZERO) == 0){
                return transmissionFile;
            }

            //Vérification de la provision
            AccountDetailRequestDTO accountDetailRequestDTO = new AccountDetailRequestDTO();
            accountDetailRequestDTO.setAccount(transmissionFile.getAccountNumber());
            accountDetailRequestDTO.setBranch(transmissionFile.getAccountCurrency());
            accountDetailRequestDTO.setCurrency(transmissionFile.getAccountCurrency());
            ResponseEntity<AccountDto> response = sibClient.getAccountDetail(accountDetailRequestDTO);
            if(response.getStatusCode().is5xxServerError()) {
                log.error("sibClient.getAccountDetail error, status code: {}, body: {}", response.getStatusCode(), Objects.requireNonNull(response.getBody()));
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la récupération des détails du compte "+transmissionFile.getAccountNumber());
            }
            if(!response.getStatusCode().is2xxSuccessful()) {
                log.error("sibClient.getAccountDetail error, status code: {}, body: {}", response.getStatusCode(), Objects.requireNonNull(response.getBody()));
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors de la récupération des détails du compte "+response.getBody().toString());
            }

            AccountDto accountDto = response.getBody();
            if(accountDto.getAvailableBalance().compareTo(amountToReserved) < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Solde insuffisant dans le compte "+transmissionFile.getAccountNumber()+"pour un deposit total de "+depositClientAmount+" et pour une assurance de "+insuranceTotalAmount+", un total de "+amountToReserved);
            }

            //Faire une reservation de fond
            CreateFundReservationRequestDTO fundReservationRequestDTO = new CreateFundReservationRequestDTO();
            fundReservationRequestDTO.setAccountBranch(accountDetailRequestDTO.getBranch());
            fundReservationRequestDTO.setAccountCurrency(accountDetailRequestDTO.getCurrency());
            fundReservationRequestDTO.setAccountNumber(accountDetailRequestDTO.getAccount());
            fundReservationRequestDTO.setBranch(accountDetailRequestDTO.getBranch());
            fundReservationRequestDTO.setAmount(amountToReserved);
            LocalDate currentDate = LocalDate.now();
            LocalDate nextMonth = currentDate.plusMonths(1);
            fundReservationRequestDTO.setMaturityDate(nextMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            ResponseEntity<FundReservationResponseDto> fundReservationResponse = sibClient.createFundReservation(fundReservationRequestDTO);
            if(fundReservationResponse.getStatusCode().is5xxServerError()) {
                log.error("sibClient.createFundReservation error, status code: {}, body: {}", fundReservationResponse.getStatusCode(), Objects.requireNonNull(fundReservationResponse.getBody()));
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la reservation de fonds sur le compte "+transmissionFile.getAccountNumber());
            }
            if(!fundReservationResponse.getStatusCode().is2xxSuccessful()) {
                log.error("sibClient.createFundReservation error, status code: {}, body: {}", fundReservationResponse.getStatusCode(), Objects.requireNonNull(fundReservationResponse.getBody()));
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors de la reservation de fonds sur le compte "+fundReservationResponse.getBody().toString());
            }
            FundReservationResponseDto fundReservationResponseDto = fundReservationResponse.getBody();
            if(Integer.parseInt(fundReservationResponseDto.getStatusCode()) < 0){
                log.error("sibClient.createFundReservation error, status code: {}, body: {}", fundReservationResponse.getStatusCode(), Objects.requireNonNull(fundReservationResponse.getBody()));
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors de la reservation de fonds sur le compte "+fundReservationResponse.getBody().toString());
            }

            transmissionFile.setIndProvision(true);
            transmissionFile.setIndCancelFundReservation(false);
            transmissionFile.setOperationCode(fundReservationResponseDto.getOperationCode());
            transmissionFile.setNature(fundReservationResponseDto.getNature());
            transmissionFile.setEvent(fundReservationResponseDto.getEvent());
            transmissionFileRepository.save(transmissionFile);
        }
        catch (ApiException e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId());
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }
        catch (Exception e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId(), e);
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }

        return transmissionFile;
    }

    BigDecimal getInsuranceAmount(Insurance insurance, BigDecimal capitalAmount){
        BigDecimal insuranceAmount = BigDecimal.ZERO;
        /**
         * Calcul du montant de l'assurance avec le taux et le montant forfait
         * insuranceAmount = capitalAmount * taux/100 + montant
         **/
        if(insurance.getInsuranceFormula() == null && (insurance.getAmount().compareTo(BigDecimal.ZERO) > 0 || insurance.getRate().compareTo(BigDecimal.ZERO) > 0)){
            insuranceAmount = capitalAmount
                    .multiply(insurance.getRate())
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_DOWN);

            insuranceAmount = insuranceAmount.add(insurance.getAmount());
        }

        /**
         * Calcul du montant de l'assurance crédit
         * insuranceAmount = capitalAmount * 0,01 + 1000 + ((capitalAmount * 0,01 + 1000) * 0,1)
         **/
        else if (InsuranceFormula.ASSURANCE_CREDIT.equals(insurance.getInsuranceFormula())){
            BigDecimal terme = capitalAmount
                    .multiply(BigDecimal.valueOf(0.01))
                    .add(BigDecimal.valueOf(1000));

            insuranceAmount = terme
                    .multiply(BigDecimal.valueOf(0.10))
                    .add(terme)
                    .setScale(0, RoundingMode.HALF_UP);
        }

        /**
         * Calcul du montant de l'assurance VIE
         * insuranceAmount = capitalAmount * 0,004
         **/
        else if (InsuranceFormula.ASSURANCE_VIE.equals(insurance.getInsuranceFormula())){
            insuranceAmount = capitalAmount
                    .multiply(BigDecimal.valueOf(0.004))
                    .setScale(0, RoundingMode.HALF_UP);
        }

        return insuranceAmount;
    }


    //Création du dossier de crédit à l'état SAISI (indCreatedLoan = true)
    public TransmissionFile createLoan(TransmissionFile transmissionFile) throws ApiException, JSONException {

        try {
            //Sortir si le crédit est déjà créé
            if(transmissionFile.getIndCreatedLoan()){
                return transmissionFile;
            }

            CreditType creditType = transmissionFile.getLoanType();

            //Création du dossier de crédit à l'état SAISI
            CreateLoanRequestDTO createLoanRequestDTO = new CreateLoanRequestDTO();

            // General Informations
            createLoanRequestDTO.setBranchCode(transmissionFile.getAccountBranch());
            createLoanRequestDTO.setCurrencyCode(transmissionFile.getAccountCurrency());
            createLoanRequestDTO.setLoanTypeCode(transmissionFile.getLoanType().getCode());
            String businessGetterCode = creditType.getBusinessGetterCode();
            createLoanRequestDTO.setBusinessGetterCode(businessGetterCode != null ? businessGetterCode : "05");
            createLoanRequestDTO.setCustomerCode(transmissionFile.getCustomerCode());

            // Loan File Description
            LocalDate establishmentDate = LocalDate.now();
            createLoanRequestDTO.setEstablishmentDate(establishmentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            //Calcule date premiere échéance et du nombre d'écheances
            LocalDate firstInstallmentDate = establishmentDate.plusMonths(transmissionFile.getDeferredInMonths());
            Integer durationInMonths = transmissionFile.getDurationInMonths();
            Integer nombreEcheance = 0;
            if(transmissionFile.getDeadlineMode() == DeadlineMode.I || transmissionFile.getDeadlineMode() == DeadlineMode.M){
                firstInstallmentDate = firstInstallmentDate.plusMonths(1);
                nombreEcheance = getNombreEcheance(durationInMonths, 1);
            }
            else if(transmissionFile.getDeadlineMode() == DeadlineMode.BI){
                firstInstallmentDate = firstInstallmentDate.plusMonths(2);
                nombreEcheance = getNombreEcheance(durationInMonths, 2);
            }
            else if(transmissionFile.getDeadlineMode() == DeadlineMode.T){
                firstInstallmentDate = firstInstallmentDate.plusMonths(3);
                nombreEcheance = getNombreEcheance(durationInMonths, 3);
            }
            else if(transmissionFile.getDeadlineMode() == DeadlineMode.Q){
                firstInstallmentDate = firstInstallmentDate.plusMonths(4);
                nombreEcheance = getNombreEcheance(durationInMonths, 4);
            }
            else if(transmissionFile.getDeadlineMode() == DeadlineMode.S){
                firstInstallmentDate = firstInstallmentDate.plusMonths(6);
                nombreEcheance = getNombreEcheance(durationInMonths, 6);
            }
            else if(transmissionFile.getDeadlineMode() == DeadlineMode.A){
                firstInstallmentDate = firstInstallmentDate.plusMonths(12);
                nombreEcheance = getNombreEcheance(durationInMonths, 12);
            }
            createLoanRequestDTO.setFirstInstallmentDate(firstInstallmentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            createLoanRequestDTO.setInstallmentsNumber(String.valueOf(nombreEcheance));

            String calculationBasedOnRealNumber = "true";
            if(creditType.getCalculationBasedOnRealNumber() != null){creditType.getCalculationBasedOnRealNumber().toString();}
            createLoanRequestDTO.setCalculationBasedOnRealNumber(calculationBasedOnRealNumber);
            createLoanRequestDTO.setDeferralPeriodManagement(Optional.ofNullable(creditType.getDeferralPeriodManagement()).orElse("C"));
            createLoanRequestDTO.setInterestType(Optional.ofNullable(creditType.getInterestType()).orElse("I"));
            createLoanRequestDTO.setBaseRateCode(Optional.ofNullable(creditType.getBaseRateCode()).orElse("001"));
            String marginValue = "0";
            if(creditType.getMarginValue() != null){marginValue = creditType.getMarginValue().toString();}
            createLoanRequestDTO.setMarginValue(marginValue);
            createLoanRequestDTO.setScheduleType(Optional.ofNullable(creditType.getScheduleType()).orElse("C"));
            createLoanRequestDTO.setPeriodicityUnit(Optional.ofNullable(creditType.getPeriodicityUnit()).orElse("M"));
            createLoanRequestDTO.setRealAnnualNumberOfDays(Optional.ofNullable(creditType.getRealAnnualNumberOfDays()).orElse("360"));
            String period = "360";
            if (creditType.getPeriodUsedForCalculationInterestUnpaidAmount() != null){period = creditType.getPeriodUsedForCalculationInterestUnpaidAmount().toString();}
            createLoanRequestDTO.setPeriodUsedForCalculationInterestUnpaidAmount(period);

            // Accessories - Capital
            createLoanRequestDTO.setCapitalAmount(transmissionFile.getAmountAwarded().toString());
            createLoanRequestDTO.setCapitalMaturity(Optional.ofNullable(creditType.getCapitalMaturity()).orElse("E"));
            String capitalPeriodicity = "1";
            if (creditType.getCapitalPeriodicity() != null){capitalPeriodicity = creditType.getCapitalPeriodicity().toString();}
            createLoanRequestDTO.setCapitalPeriodicity(capitalPeriodicity);

            // Accessories - Interest
            createLoanRequestDTO.setInterestRate(transmissionFile.getInterestRateYear().toString());
            createLoanRequestDTO.setInterestMaturity(Optional.ofNullable(creditType.getInterestMaturity()).orElse("E"));
            String interestPeriodicity = "1";
            if (creditType.getInterestPeriodicity() != null){interestPeriodicity = creditType.getInterestPeriodicity().toString();}
            createLoanRequestDTO.setInterestPeriodicity(interestPeriodicity);

            // Accessories - Fees
            String feesRate = "0.25";
            if(creditType.getFeesRate() != null){feesRate = creditType.getFeesRate().toString();}
            createLoanRequestDTO.setFeesRate(feesRate);
            createLoanRequestDTO.setFeesMaturity(Optional.ofNullable(creditType.getFeesMaturity()).orElse("E"));
            String feesPeriodicity = "1";
            if (creditType.getFeesPeriodicity() != null){feesPeriodicity = creditType.getFeesPeriodicity().toString();}
            createLoanRequestDTO.setFeesPeriodicity(feesPeriodicity);
            createLoanRequestDTO.setFeesCollectionMethod(Optional.ofNullable(creditType.getFeesCollectionMethod()).orElse("M"));

            // Installment Distribution
            createLoanRequestDTO.setActorType(Optional.ofNullable(creditType.getActorType()).orElse("E"));
            createLoanRequestDTO.setPaymentMethod(Optional.ofNullable(creditType.getPaymentMethod()).orElse("01"));
            String distributedRate = "100";
            if(creditType.getDistributedRate() != null){distributedRate = creditType.getDistributedRate().toString();}
            createLoanRequestDTO.setDistributedRate(distributedRate);

            // Repayment Information sur le compte du client
            //TODO prévoir de payer sur le compte d'un fournisseur
            createLoanRequestDTO.setRepaymentBranch(transmissionFile.getAccountBranch());
            createLoanRequestDTO.setRepaymentCurrency(transmissionFile.getAccountCurrency());
            createLoanRequestDTO.setRepaymentAccount(transmissionFile.getAccountNumber());

            ResponseEntity<CreateLoanResultDTO> response = sibClient.createLoan(createLoanRequestDTO);
            if(response.getStatusCode().is5xxServerError()) {
                log.error("sibClient.createLoan error, status code: {}, body: {}", response.getStatusCode(), Objects.requireNonNull(response.getBody()));
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la création du crédit: " + response.getBody().getMessage());
            }
            if(!response.getStatusCode().is2xxSuccessful()) {
                log.error("sibClient.createLoan error, status code: {}, body: {}", response.getStatusCode(), Objects.requireNonNull(response.getBody()));
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors de la création du crédit:" + response.getBody().getMessage());
            }

            CreateLoanResultDTO createLoanResultDTO = response.getBody();
            if(Integer.parseInt(createLoanResultDTO.getStatusCode()) < 0){
                log.error("sibClient.createLoan error, status code: {}, body: {}", response.getStatusCode(), Objects.requireNonNull(response.getBody()));
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors de la création du crédit "+createLoanResultDTO.getMessage());
            }

            transmissionFile.setAmendmentNumber(createLoanResultDTO.getAmendmentNumber());
            transmissionFile.setFileNumber(createLoanResultDTO.getLoanNumber());
            transmissionFile.setOrderNumber(createLoanResultDTO.getOrderNumber());
            transmissionFile.setBranchCode(createLoanResultDTO.getBranchCode());
            transmissionFile.setIndCreatedLoan(true);
            transmissionFileRepository.save(transmissionFile);
        }
        catch (ApiException e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId());
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }
        catch (Exception e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId(), e);
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }

        return transmissionFile;
    }

    //3- TODO Récupération des informations du dossier de crédit (indGetLoanDetail = true) ==> jugé pas nécessaire pour le moment

    //4 TODO Création et mise en place des déposits et des garantie (indDeposit = true et indWarranty = true)
    public TransmissionFile createDeposits(TransmissionFile transmissionFile) {
        try {

            //Sortir si les déposits sont déjà créés
            if(transmissionFile.getIndDeposit() && transmissionFile.getIndWarranty()){
                return transmissionFile;
            }

            List<LoanTypeDeposit> loanTypeDepositList = loanTypeDepositRepository.findAllByCreditType(transmissionFile.getLoanType());
            if(loanTypeDepositList.isEmpty()){
                return transmissionFile;
            }

            for (LoanTypeDeposit loanTypeDeposit : loanTypeDepositList) {
                LoanDeposit loanDeposit = loanDepositRepository.findByTransmissionFileAndDepositAccount(transmissionFile, loanTypeDeposit.getDepositAccount());
                if (loanDeposit == null) {
                    BigDecimal depositAmount = transmissionFile.getAmountAwarded().multiply(loanTypeDeposit.getDepositAccount().getRate()).divide(new BigDecimal("100"), 0, RoundingMode.HALF_DOWN);

                    loanDeposit = new LoanDeposit();
                    loanDeposit.setTransmissionFile(transmissionFile);
                    loanDeposit.setDepositAccount(loanTypeDeposit.getDepositAccount());
                    loanDeposit.setDepositAmount(depositAmount);
                    loanDeposit.setDepositRate(loanTypeDeposit.getDepositAccount().getRate());
                    loanDeposit.setDepositType(loanTypeDeposit.getDepositAccount().getType().name());
                    loanDeposit.setDepositName(loanTypeDeposit.getDepositAccount().getName());
                    loanDeposit.setDepositDpType(loanTypeDeposit.getDepositAccount().getDpType());
                    loanDeposit.setDepositAccountingChapter(loanTypeDeposit.getDepositAccount().getAccountingChapter());

                    CreateCompteRequestDTO createCompteRequestDTO = new CreateCompteRequestDTO();
                    createCompteRequestDTO.setBranchCode(transmissionFile.getBranchCode());
                    createCompteRequestDTO.setCurrencyCode(loanTypeDeposit.getDepositAccount().getAccountType().getCurrencyCode());
                    createCompteRequestDTO.setCustomerCode(transmissionFile.getCustomerCode());
                    createCompteRequestDTO.setAccountType(loanTypeDeposit.getDepositAccount().getAccountType().getCode());
                    ResponseEntity<CreateCompteResultDTO> createCompteResponse = sibClient.createAccount(createCompteRequestDTO);
                    if(createCompteResponse.getStatusCode() != HttpStatus.OK){
                        log.error("Erreur lors de la création de compte déposit: {}", Objects.requireNonNull(createCompteResponse.getBody()));
                        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur est survenue lors de la création de compte de déposit");
                    }
                    CreateCompteResultDTO createCompteResultDTO = createCompteResponse.getBody();
                    if(!createCompteResultDTO.getAccountIsCreated()){
                        throw new ApiException(HttpStatus.BAD_REQUEST, createCompteResultDTO.getMessage());
                    }

                    loanDeposit.setDepositAccountNumber(createCompteResultDTO.getNumeroCompte());
                    loanDeposit.setCreditedAccountNumber(createCompteResultDTO.getNumeroCompte());
                    loanDeposit.setCreditedAccountBranchCode(createCompteResultDTO.getAgenceCompte());

                    CreateTransferRequestDto createTransferRequestDTO = new CreateTransferRequestDto();
                    createTransferRequestDTO.setTotalAmount(depositAmount);
                    createTransferRequestDTO.setOrderedName(transmissionFile.getCustomerName());
                    createTransferRequestDTO.setBranchToCredited(createCompteResultDTO.getNumeroCompte());
                    createTransferRequestDTO.setAccountToCredited(createCompteResultDTO.getAgenceCompte());
                    createTransferRequestDTO.setBenefName(transmissionFile.getCustomerName());
                    if(loanTypeDeposit.getDepositAccount().getType().equals(DepositType.CLIENT)){
                        //Mise en place du déposite client
                        createTransferRequestDTO.setAccountToDebited(transmissionFile.getAccountNumber());
                        createTransferRequestDTO.setBranchToDebited(transmissionFile.getAccountBranch());
                        createTransferRequestDTO.setTransferReason("Constitution Deposit Client "+ loanTypeDeposit.getDepositAccount().getRate()+" du dossier de crédit numéro "+transmissionFile.getFileNumber()+"/"+transmissionFile.getAmendmentNumber());
                        createTransfer(createTransferRequestDTO);

                        loanDeposit.setDebitedAccountNumber(transmissionFile.getAccountNumber());
                        loanDeposit.setDebitedAccountBranchCode(transmissionFile.getAccountBranch());
                    }
                    else {
                        //Mise en place du déposite Autre
                        createTransferRequestDTO.setAccountToDebited(loanTypeDeposit.getDepositAccount().getAccountNumber());
                        createTransferRequestDTO.setBranchToDebited(loanTypeDeposit.getDepositAccount().getAccountBranchCode());
                        createTransferRequestDTO.setTransferReason(loanTypeDeposit.getDepositAccount().getName()+" client: "+transmissionFile.getFileNumber()+", crédit: "+transmissionFile.getAmendmentNumber());
                        createTransfer(createTransferRequestDTO);

                        loanDeposit.setDebitedAccountNumber(loanTypeDeposit.getDepositAccount().getAccountNumber());
                        loanDeposit.setDebitedAccountBranchCode(loanTypeDeposit.getDepositAccount().getAccountBranchCode());

                    }

                    loanDepositRepository.save(loanDeposit);

                    transmissionFile.setIndDeposit(true);
                    transmissionFile.setIndWarranty(true);
                    transmissionFileRepository.save(transmissionFile);
                }
            }
        }
        catch (ApiException e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId());
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }
        catch (Exception e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId(), e);
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }

        return transmissionFile;
    }

    private void createTransfer(CreateTransferRequestDto createTransferRequestDTO){
        ResponseEntity<CreateTransferResponseDto> createTransferResponse = sibClient.createTransfer(createTransferRequestDTO);
        if(createTransferResponse.getStatusCode() != HttpStatus.OK){
            log.error("Erreur lors de la création de transfer déposit: {}", Objects.requireNonNull(createTransferResponse.getBody()));
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur est survenue lors de la création de transfert déposit");
        }
        CreateTransferResponseDto createTransferResponseDto = createTransferResponse.getBody();
        if(!createTransferResponseDto.getTransferSuccess()){
            throw new ApiException(HttpStatus.BAD_REQUEST, createTransferResponseDto.getMessage());
        }
    }

    //5 Mise en place des assurances (indInsurance = true)
    public TransmissionFile createInssurance(TransmissionFile transmissionFile) {
        try {
            //Sortir si l'assurance est déjà créée
            if(transmissionFile.getIndInsurance()){
                return transmissionFile;
            }

            //Liste des assurances à créer
            List<LoanTypeInsurance> loanTypeInsuranceList = loanTypeInsuranceRepository.findAllByCreditType(transmissionFile.getLoanType());
            if (loanTypeInsuranceList.isEmpty()) {
                return transmissionFile;
            }

            for(LoanTypeInsurance loanTypeInsurance : loanTypeInsuranceList){
                //Vérifier si l'assurance est déjà créée
                LoanInsurance loanInsurance = loanInssuranceRepository.findByTransmissionFileAndInsurance(transmissionFile, loanTypeInsurance.getInsurance());
                if(loanInsurance == null){
                    BigDecimal insuranceAmount = getInsuranceAmount(loanTypeInsurance.getInsurance(), transmissionFile.getAmountAwarded());
                    CreateTransferRequestDto createTransferRequestDTO = new CreateTransferRequestDto();
                    createTransferRequestDTO.setTotalAmount(insuranceAmount);
                    createTransferRequestDTO.setOrderedName(transmissionFile.getCustomerName());
                    createTransferRequestDTO.setBranchToCredited(loanTypeInsurance.getInsurance().getAccountNumber());
                    createTransferRequestDTO.setAccountToCredited(loanTypeInsurance.getInsurance().getAccountBranchCode());
                    createTransferRequestDTO.setBenefName(loanTypeInsurance.getInsurance().getName());
                    createTransferRequestDTO.setAccountToDebited(transmissionFile.getAccountNumber());
                    createTransferRequestDTO.setBranchToDebited(transmissionFile.getAccountBranch());
                    createTransferRequestDTO.setTransferReason("Frais Assurance "+loanTypeInsurance.getInsurance().getName()+" du dossier de crédit numéro "+transmissionFile.getFileNumber()+"/"+transmissionFile.getAmendmentNumber());
                    createTransfer(createTransferRequestDTO);

                    loanInsurance = new LoanInsurance();
                    loanInsurance.setTransmissionFile(transmissionFile);
                    loanInsurance.setInsurance(loanTypeInsurance.getInsurance());
                    loanInsurance.setInsuranceAmount(insuranceAmount);
                    loanInssuranceRepository.save(loanInsurance);
                }
            }

            transmissionFile.setIndInsurance(true);
            transmissionFile = transmissionFileRepository.save(transmissionFile);
        }
        catch (ApiException e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId());
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }
        catch (Exception e){
            log.error("Erreur lors de la vérification de provision du fichier de transmission [id={}]", transmissionFile.getId(), e);
            transmissionFile.setErrorMessage(e.getMessage());
            transmissionFileRepository.save(transmissionFile);
        }

        return transmissionFile;
    }


    public Integer getNombreEcheance(Integer durationInMonths, Integer periodInMonth) {

        if (durationInMonths == 0) {
            throw new IllegalArgumentException("Division par zéro impossible");
        }

        if(durationInMonths < periodInMonth){
            throw new ApiException(HttpStatus.BAD_REQUEST, "La durée en mois ne peut être inférieur à "+periodInMonth+" vue la périodicité choisie");
        }

        double resultat = (double) durationInMonths / periodInMonth;

        if(resultat != 0){
            throw new ApiException(HttpStatus.BAD_REQUEST, "La durée en mois doit être divisible par la périodicité choisie (par "+periodInMonth+" mois)");
        }

        return  durationInMonths / periodInMonth;
    }


}
