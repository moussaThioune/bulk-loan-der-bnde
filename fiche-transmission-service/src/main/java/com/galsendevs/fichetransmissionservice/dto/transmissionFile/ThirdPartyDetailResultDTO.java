package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyDetailResultDTO {

    private String thirdPartyNumber;
    private String displayedName;
    private String thirdPartyType;
    private String lastName;

    // titleCode
    private String titleCode;
    private String titleDesignation;

    private boolean guarantor;

    // thirdPartySituation
    private String nationalityCode;
    private String nationalityDesignation;
    private String countryOfResidenceCode;
    private String countryOfResidenceDesignation;

    // monitoring
    private String contactUserCode;
    private String contactUserName;
    private String lastModificationDate;
    private String lastModificationUserCode;
    private String lastModificationUserName;

    // individualThirdPartyInformation
    private String firstName;
    private String middleName;

    // birthInformation
    private String holderSex;
    private String maidenName;
    private String birthDate;
    private String birthCity;
    private String birthCounty;
    private String holderMotherName;

    // idPaperInformation
    private String idPaperTypeCode;
    private String idPaperTypeDesignation;
    private Long idPaperNumber;
    private String idPaperDeliveryPlace;
    private String organisationWhichDeliver;
    private String nationalIdentifier;

    // situationInformation
    private String familyStatusCode;
    private String familyStatusDesignation;

    // phoneNumbersList
    private String phoneType;
    private String phoneTypeDesignation;
    private String phoneNumber;
    private String phoneFormatCode;
    private String phoneFormatDesignation;
}