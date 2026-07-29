package org.stt.sib_service.dto.amplitude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDetailResultDTO {

    private String statusCode;
    private String message;

    private String customerCode;
    private String customerType;
    private String titleCode;
    private String titleDesignation;
    private String lastname;
    private String nameToReturn;

    private String nationalityCode;
    private String nationalityDesignation;
    private String countryOfResidenceCode;
    private String countryOfResidenceDesignation;
    private String legalSituationCode;
    private String legalSituationDesignation;

    private String firstname;
    private String familyStatusCode;
    private String familyStatusDesignation;
    private String holderSex;
    private String birthDate;
    private String birthCity;
    private String birthCountryCode;
    private String birthCountry; //birthCountryDesigation

    private String idPaperTypeCode;
    private String idPaperTypeDesignation;
    private String idPaperNumber;
    private String idPaperDeliveryDate;
    private String idPaperDeliveryPlace;
    private String idPaperValidityDate;

    //Pour les entreprise
    private String tradeNameToDeclare;
    private String nationalIdentifier;
    private String socialIdentityNumber;
    private String companyCreationDate;
    private String legalFormCode;
    private String legalFormDesignation;

    // Attributs généraux
    private String branchCode;
    private String branchDesignation;
    private String customerOfficerCode;
    private String customerOfficerName;
    private String qualityCode;
    private String qualityDesignation;
    private String internalCategoryCode;
    private String internalCategoryDesignation;
    private String segmentCode;
    private String segmentDesignation;

    private String creationDate;
    private String lastModificationDate;
    private String userWhoCreated;


    private String activeProfileCode;
    private String activeProfileDesignation;

    private String activityFieldCode;
    private String activityFieldDesignation;


    private List<AddressDTO> addresses;

    private List<PhoneDTO> phones;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressDTO {
        private String addressTypeCode;
        private String addressTypeDesignation;
        private String addressFormat;
        private String emailAddress;
        private String addressLine1;
        private String city;
        private String countryCode;
        private String countryDesignation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneDTO {
        private String phoneTypeCode;
        private String phoneTypeDesignation;
        private String phoneNumber;
    }
}