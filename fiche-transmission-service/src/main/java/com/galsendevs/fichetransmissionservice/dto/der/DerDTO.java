package com.galsendevs.fichetransmissionservice.dto.der;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DerDTO {

    private String idempotency_key;
    private String partner_code;
    private List<TransmissionFileItemDTO> transmission_files;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransmissionFileItemDTO {

        private String reference_der;
        private String recipient_id;

        private String firstname;
        private String lastname;
        private String gender;
        private String address;
        private LocalDate date_of_birth;
        private String birthplace;
        private String country;
        private String region;
        private String department;
        private String town;

        private CidDTO cid;
        private PhoneDTO phone;

        private LocalDate transfer_order_date;
        private String counter;
        private String client_type;
        private String structure_name;
        private String legal_form;
        private String ninea;
        private RccmDTO rccm;

        private Integer rate_insurance_premium;
        private String loan_type;
        private String project_title;
        private String code_sector;
        private String code_activity;
        private String financial_product;
        private String project_designation;
        private String portfolio_manager;

        private String status;
        private LocalDate committee_date;
        private String committee_reference;
        private BigDecimal amount_awarded;
        private BigDecimal amount_contributed;
        private BigDecimal amount_requested;
        private String conditions_pecedent;

        private List<LoanTermDTO> loan_terms;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CidDTO {
        private LocalDate issue_date;
        private LocalDate expire_date;
        private String type;
        private String number;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneDTO {
        private String phone1;
        private String phone2;
        private String phone3;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RccmDTO {
        private String issue_place;
        private LocalDate issue_date;
        private String number;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanTermDTO {
        private Boolean grace_total;
        private BigDecimal amount;
        private Integer interest_rate_year;
        private Integer deferred_in_months;
        private Integer duration_in_months;
        private String deadline_mode;
        private String financing_type;
        private String source_of_funding;
        private String guarantee;
        private String lessor_acronym;
        private String lessor_name;
        private Integer quote_part;
        private String term_priority;
        private String term_type;
        private List<DisbursementItemDTO> disbursement;
    }
}
