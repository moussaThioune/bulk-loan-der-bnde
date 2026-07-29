package com.galsendevs.fichetransmissionservice.services;

import com.galsendevs.fichetransmissionservice.dto.PaymentOrderDetailDto;
import com.galsendevs.fichetransmissionservice.dto.PaymentOrderSearchDto;
import com.galsendevs.fichetransmissionservice.dto.PoBeneficiarieDto;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.OvRequestDto;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.PageResponseDto;
import com.galsendevs.fichetransmissionservice.entite.loan.PaymentOrder;
import com.galsendevs.fichetransmissionservice.entite.loan.PoBeneficiarie;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.PaymentOrderRepository;
import com.galsendevs.fichetransmissionservice.repository.PaymentOrderSpecification;
import com.galsendevs.fichetransmissionservice.repository.PoBeneficiarieRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrderService {

    private final PaymentOrderRepository paymentOrderRepository;
    private final TransmissionFileRepository transmissionFileRepository;
    private final PoBeneficiarieRepository poBeneficiarieRepository;

    public String saveOrdreVirement(OvRequestDto ovRequestDto) throws ApiException {
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setDate(ovRequestDto.getDateOv());
        paymentOrder.setNumero(ovRequestDto.getNumeroOv());
        paymentOrder.setAmount(ovRequestDto.getMontantOv());
        paymentOrder.setAccountNumber(ovRequestDto.getAccountNumber());
        paymentOrder.setPartnerCode(ovRequestDto.getPartnerCode());
        paymentOrder.setUrl(ovRequestDto.getUrlOv());
        paymentOrder = paymentOrderRepository.save(paymentOrder);

        PaymentOrder finalPaymentOrder = paymentOrder;
        ovRequestDto.getBeneficiaries().forEach(beneficiary -> {
            TransmissionFile transmissionFile = transmissionFileRepository.findByPartenerReference(beneficiary.getReferenceDer());
            if(transmissionFile == null){
                throw new ApiException(HttpStatus.BAD_REQUEST, "Transmission file with partner reference "+beneficiary.getReferenceDer()+" not found");
            }

            if(

                    transmissionFile.getStatus() == FileStatus.CREATE
                            || transmissionFile.getStatus() == FileStatus.VALIDATE
                            || transmissionFile.getStatus() == FileStatus.CANNCELLED
                            || transmissionFile.getStatus() == FileStatus.REJECTED
            ){
                throw new ApiException(HttpStatus.FORBIDDEN, "On ne peut pas donner un ordre de virement pour dossier avec le statut "+transmissionFile.getStatus().name());
            }

            BigDecimal amountToBeDisbursed = Optional
                    .ofNullable(poBeneficiarieRepository.sumAmountToBeDisbursed(transmissionFile))
                    .orElse(BigDecimal.ZERO)
                    .add(beneficiary.getAmountToBeDisbursed());
            if(amountToBeDisbursed.compareTo(transmissionFile.getAmountAwarded()) > 0){
                throw new ApiException(HttpStatus.FORBIDDEN, "Le montant total à décaisser ne peux pas dépasser "+transmissionFile.getAmountAwarded()+" validé par le commité (montant actuel décaissé ou en cours est "+amountToBeDisbursed+").");
            }

            PoBeneficiarie poBeneficiarie = new PoBeneficiarie();
            poBeneficiarie.setPaymentOrder(finalPaymentOrder);
            poBeneficiarie.setReferenceDer(beneficiary.getReferenceDer());
            poBeneficiarie.setTransmissionFile(transmissionFile);
            poBeneficiarie.setAmountToBeDisbursed(beneficiary.getAmountToBeDisbursed());
            poBeneficiarie.setPart(beneficiary.getPart());
            poBeneficiarie.setNin(beneficiary.getNin());
            poBeneficiarieRepository.save(poBeneficiarie);

            if(transmissionFile.getStatus() == FileStatus.COMMITTEE_VALIDATE){
                transmissionFile.setStatus(FileStatus.APPROVED);
                transmissionFileRepository.save(transmissionFile);
            }
        });


        //TODO notification par mail le nombre d'ordre de virement en attente

        return paymentOrder.getId();
    }


    public Page<PaymentOrderSearchDto> search(
            int page, int size,
            String query,
            String numero,
            String accountNumber,
            String partnerCode,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startDate,
            LocalDate endDate
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));

        /*Specification<PaymentOrder> spec = Specification
                .where(PaymentOrderSpecification.globalSearch(query))
                .and(PaymentOrderSpecification.hasNumero(numero))
                .and(PaymentOrderSpecification.hasAccountNumber(accountNumber))
                .and(PaymentOrderSpecification.hasPartnerCode(partnerCode))
                .and(PaymentOrderSpecification.amountBetween(minAmount, maxAmount))
                .and(PaymentOrderSpecification.dateBetween(startDate, endDate));

        Page<PaymentOrder> result = paymentOrderRepository.findAll(spec, pageable);

        return PageResponseDto.<PaymentOrderSearchDto>builder()
                .content(result.getContent())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
        */

        Page<PaymentOrderSearchDto> result = paymentOrderRepository.search(
                numero,
                accountNumber,
                partnerCode,
                minAmount,
                maxAmount,
                startDate,
                endDate,
                pageable
        );

        return result;
    }

    public List<PoBeneficiarie> getPoBeneficiarieByTransmissionFile(String transmissionFileId) {
        Optional<TransmissionFile> transmissionFile = transmissionFileRepository.findById(transmissionFileId);
        if (!transmissionFile.isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "transmission file not found");
        }
        return poBeneficiarieRepository.findAllByTransmissionFile(transmissionFile.get());
    }

    @Transactional(readOnly = true)
    public PaymentOrderDetailDto getById(String id) {

        PaymentOrder paymentOrder = paymentOrderRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Payment Order not found"));

        List<PoBeneficiarieDto> beneficiaries = poBeneficiarieRepository
                .findByPaymentOrderOrderByDateCreationAsc(paymentOrder)
                .stream()
                .map(b -> PoBeneficiarieDto.builder()
                        .id(b.getId())
                        .referenceDer(b.getReferenceDer())
                        .amountToBeDisbursed(b.getAmountToBeDisbursed())
                        .part(b.getPart())
                        .nin(b.getNin())
                        .disbursed(b.getDisbursed())
                        .disbursedDate(b.getDisbursedDate())
                        .build())
                .toList();

        return PaymentOrderDetailDto.builder()
                .id(paymentOrder.getId())
                .date(paymentOrder.getDate())
                .numero(paymentOrder.getNumero())
                .amount(paymentOrder.getAmount())
                .accountNumber(paymentOrder.getAccountNumber())
                .partnerCode(paymentOrder.getPartnerCode())
                .url(paymentOrder.getUrl())
                .dateCreation(paymentOrder.getDateCreation())
                .beneficiaries(beneficiaries)
                .build();
    }
}
