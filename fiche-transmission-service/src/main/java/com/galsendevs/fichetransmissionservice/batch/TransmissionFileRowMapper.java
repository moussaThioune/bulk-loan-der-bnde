package com.galsendevs.fichetransmissionservice.batch;

import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import com.galsendevs.fichetransmissionservice.enums.TermPriority;
import com.galsendevs.fichetransmissionservice.enums.TermType;
import com.galsendevs.fichetransmissionservice.repository.DisbursementRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PartnerRepository;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class TransmissionFileRowMapper implements RowMapper<TransmissionFile> {

    private final PartnerRepository partnerRepository;
    private final CreditTypeRepository creditTypeRepository;
    private final DisbursementRepository disbursementRepository;

    public TransmissionFileRowMapper(PartnerRepository partnerRepository,
                                     CreditTypeRepository creditTypeRepository,
                                     DisbursementRepository disbursementRepository) {
        this.partnerRepository = partnerRepository;
        this.creditTypeRepository = creditTypeRepository;
        this.disbursementRepository = disbursementRepository;
    }

    @Override
    public TransmissionFile mapRow(ResultSet rs, int rowNum) throws SQLException {

        TransmissionFile transmissionFile = new TransmissionFile();

        // Identifiants
        transmissionFile.setId(rs.getString("id"));
        transmissionFile.setPartenerReference(rs.getString("partener_reference"));
        transmissionFile.setIdempotencyKey(rs.getString("idempotency_key"));

        // Partner
        String partnerId = rs.getString("partner_id");
        Partner partner = partnerRepository.findById(partnerId).orElse(null);
        transmissionFile.setPartner(partner);

        // Envoi
        transmissionFile.setSentToPartner(rs.getBoolean("sent_to_partner"));

        if (rs.getDate("sent_date") != null) {
            transmissionFile.setSentDate(LocalDateTime.from(rs.getDate("sent_date").toLocalDate()));
        }

        // Client
        transmissionFile.setCustomerCode(rs.getString("customer_code"));
        transmissionFile.setCustomerName(rs.getString("customer_name"));

        //Client acccount
        transmissionFile.setAccountNumber(rs.getString("account_numbere"));
        transmissionFile.setAccountBranch(rs.getString("account_branch"));
        transmissionFile.setAccountCurrency(rs.getString("account_currency"));

        // Loan info
        transmissionFile.setLoanType(creditTypeRepository.findById(rs.getString("loan_type_id")).orElse(null));
        transmissionFile.setRateInsurancePremium(rs.getBigDecimal("rate_insurance_premium"));
        transmissionFile.setRateInsurancePremium(rs.getBigDecimal("rate_insurance_premium"));
        transmissionFile.setProjectTitle(rs.getString("project_title"));
        transmissionFile.setActivityCode(rs.getString("activity_code"));
        transmissionFile.setActivityName(rs.getString("activity_name"));
        transmissionFile.setSubActivityCode(rs.getString("sub_activity_code"));
        transmissionFile.setSubActivityName(rs.getString("sub_activity_name"));
        transmissionFile.setFinancialProduct(rs.getString("financial_product"));
        transmissionFile.setProjectDesignation(rs.getString("project_designation"));
        transmissionFile.setPortfolioManagerNumber(rs.getString("portfolio_manager_number"));
        transmissionFile.setPortfolioManagerName(rs.getString("portfolio_manager_name"));

        // Loan terms
        transmissionFile.setGraceTotal(rs.getBoolean("grace_total"));
        transmissionFile.setInterestRateYear(rs.getBigDecimal("interest_rate_year"));
        transmissionFile.setDeferredInMonths(rs.getInt("deferred_in_months"));
        transmissionFile.setDurationInMonths(rs.getInt("duration_in_months"));

        String deadlineMode = rs.getString("deadline_mode");
        if (deadlineMode != null) {
            transmissionFile.setDeadlineMode(DeadlineMode.valueOf(deadlineMode));
        }

        transmissionFile.setSourceOfFunding(rs.getString("source_of_funding"));
        transmissionFile.setGuarantee(rs.getString("guarantee"));
        transmissionFile.setLessorAcronym(rs.getString("lessor_acronym"));
        transmissionFile.setLessorName(rs.getString("lessor_name"));
        transmissionFile.setQuotePart(rs.getInt("quote_part"));

        String termPriority = rs.getString("term_priority");
        if (termPriority != null) {
            transmissionFile.setTermPriority(TermPriority.valueOf(termPriority));
        }

        String termType = rs.getString("term_type");
        if (termType != null) {
            transmissionFile.setTermType(TermType.valueOf(termType));
        }

        // Committee
        if (rs.getDate("committee_date") != null) {
            transmissionFile.setCommitteeDate(rs.getDate("committee_date").toLocalDate());
        }

        transmissionFile.setCommitteeReference(rs.getString("committee_reference"));
        transmissionFile.setAmountAwarded(rs.getBigDecimal("amount_awarded"));
        transmissionFile.setAmountContributed(rs.getBigDecimal("amount_contributed"));
        transmissionFile.setAmountRequested(rs.getBigDecimal("amount_requested"));
        transmissionFile.setConditionsPecedent(rs.getString("conditions_pecedent"));


        // Status
        String status = rs.getString("status");
        if (status != null) {
            transmissionFile.setStatus(FileStatus.valueOf(status));
        }

        //Disboursement
        transmissionFile.setDisbursements(disbursementRepository.findAllByTransmissionFile(transmissionFile));

        // Dates
        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            transmissionFile.setDateCreation(dateCreation.toLocalDateTime());
        }

        transmissionFile.setCreatedByUser(rs.getString("created_by_user"));

        Timestamp validationDate = rs.getTimestamp("date_validation");
        if (validationDate != null) {
            transmissionFile.setDateValidation(validationDate.toLocalDateTime());
        }

        transmissionFile.setValidatedByUser(rs.getString("validated_by_user"));

        // Crédit créé
        transmissionFile.setFileNumber(rs.getString("file_number"));
        transmissionFile.setBranchCode(rs.getString("branch_code"));
        transmissionFile.setAmendmentNumber(rs.getString("amendment_number"));

        return transmissionFile;
    }
}