package org.stt.sib_service.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AccountDetailResponseDTO {

    @JsonProperty("accountNumber")
    private String accountNumber;

    @JsonProperty("accountDesignation")
    private String accountDesignation;

    @JsonProperty("accountingBalance")
    private Double accountingBalance;

    @JsonProperty("indicativeBalance")
    private Double indicativeBalance;

    @JsonProperty("availableBalance")
    private Double availableBalance;

    @JsonProperty("openingDate")
    private String openingDate;

    @JsonProperty("closedAccount")
    private Boolean closedAccount;

    @JsonProperty("customerNumber")
    private String customerNumber;

    @JsonProperty("customerName")
    private String customerName;

    @JsonProperty("branchCode")
    private String branchCode;

    @JsonProperty("branchDesignation")
    private String branchDesignation;

    @JsonProperty("currencyCode")
    private String currencyCode;

    @JsonProperty("currencyDesignation")
    private String currencyDesignation;

    @JsonProperty("productCode")
    private String productCode;

    @JsonProperty("productDesignation")
    private String productDesignation;

    @JsonProperty("ibanAccount")
    private String ibanAccount;
}