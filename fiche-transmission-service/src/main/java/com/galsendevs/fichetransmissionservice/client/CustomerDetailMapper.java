package com.galsendevs.fichetransmissionservice.client;
import com.galsendevs.fichetransmissionservice.dto.CustomerDetailDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.CidDto;
import com.galsendevs.fichetransmissionservice.dto.partner.PhoneDto;
import com.galsendevs.fichetransmissionservice.dto.partner.TransmissionFileItemDto;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.CustomerLeadersResultDTO;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.ThirdPartyDetailResultDTO;
import com.galsendevs.fichetransmissionservice.enums.CidType;
import com.galsendevs.fichetransmissionservice.enums.Gender;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;


@Slf4j
public class CustomerDetailMapper {

    public static void mapAmplitudeToItemDto(CustomerDetailDTO data,
                                             ThirdPartyDetailResultDTO thirdPartyDetailResultDTO,
                                             TransmissionFileItemDto dto) {
        try {
            if ("-1".equals(data.getStatusCode())) {
                throw new RuntimeException("Amplitude error: statusCode=-1");
            }

            String customerTypeStr = data.getCustomerType();
            int customerType = (customerTypeStr != null && !customerTypeStr.isBlank())
                    ? Integer.parseInt(customerTypeStr.trim())
                    : 0;


            if (isNotBlank(data.getLastname()))   dto.setLastname(data.getLastname());
            if (isNotBlank(data.getFirstname()))  dto.setFirstname(data.getFirstname());

            if (data.getPhones() != null) {
                PhoneDto phoneDto = new PhoneDto();
                if (data.getPhones().size() > 0)
                    phoneDto.setPhone1(formatPhone(data.getPhones().get(0).getPhoneNumber()));
                if (data.getPhones().size() > 1)
                    phoneDto.setPhone2(formatPhone(data.getPhones().get(1).getPhoneNumber()));
                if (data.getPhones().size() > 2)
                    phoneDto.setPhone3(formatPhone(data.getPhones().get(2).getPhoneNumber()));
                dto.setPhone(phoneDto);
            }

            if (data.getAddresses() != null) {
                for (CustomerDetailDTO.AddressDTO address : data.getAddresses()) {
                    if (address.getAddressTypeCode().equalsIgnoreCase("D")
                            && address.getAddressFormat().equalsIgnoreCase("GE")){
                        dto.setAddress(address.getCity()+" - "+address.getAddressLine1());
                    }
                }
            }

            if (customerType == 1) {
                mapIndividual(data, dto);
            } else if (customerType == 2 || customerType == 3) {
                mapCorporate(data, thirdPartyDetailResultDTO, dto);
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Erreur mapping -> TransmissionFileItemDto: {}", e.getMessage());
            throw new RuntimeException("Mapping failed: " + e.getMessage(), e);
        }
    }

    private static void mapIndividual(CustomerDetailDTO data, TransmissionFileItemDto dto) {

        if ("M".equalsIgnoreCase(data.getHolderSex())) {
            dto.setGender(Gender.HOMME);
        } else if ("F".equalsIgnoreCase(data.getHolderSex())) {
            dto.setGender(Gender.FEMME);
        }
        if (isNotBlank(data.getBirthDate()) && data.getBirthDate().length() >= 10) {
            dto.setDateOfBirth(java.time.LocalDate.parse(data.getBirthDate().substring(0, 10)));
        }

        if (isNotBlank(data.getBirthCity())) {
            dto.setBirthplace(data.getBirthCity());
        }

        CidDto cid = new CidDto();
        if ("00001".equals(data.getIdPaperTypeCode())) {
            cid.setType(CidType.cni);
            cid.setNumber(isNotBlank(data.getNationalIdentifier()) ? data.getNationalIdentifier() : data.getIdPaperNumber());
        } else {
            cid.setType(CidType.passeport);
            cid.setNumber(data.getIdPaperNumber());
        }
        dto.setCid(cid);
    }

    private static void mapCorporate(CustomerDetailDTO data,
                                     ThirdPartyDetailResultDTO thirdPartyDetailResultDTO,
                                     TransmissionFileItemDto dto) {
        String name = isNotBlank(data.getNameToReturn()) ? data.getNameToReturn() : data.getLastname();
        dto.setStructureName(name);
        dto.setFirstname(thirdPartyDetailResultDTO.getFirstName());
        dto.setLastname(thirdPartyDetailResultDTO.getLastName());

        if("M".equals(thirdPartyDetailResultDTO.getHolderSex())){
            dto.setGender(Gender.HOMME);
        }
        else if("F".equals(thirdPartyDetailResultDTO.getHolderSex())){
            dto.setGender(Gender.FEMME);
        }

        if(thirdPartyDetailResultDTO.getBirthDate() != null && !"".equals(thirdPartyDetailResultDTO.getBirthDate())){
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-ddXXX");
            TemporalAccessor ta = formatter.parse(thirdPartyDetailResultDTO.getBirthDate());
            dto.setDateOfBirth(LocalDate.from(ta));
        }

        dto.setBirthplace(thirdPartyDetailResultDTO.getBirthCity());
        CidDto cid = new CidDto();
        if ("00001".equals(data.getIdPaperTypeCode())) {
            cid.setType(CidType.cni);
            cid.setNumber(isNotBlank(data.getNationalIdentifier()) ? data.getNationalIdentifier() : data.getIdPaperNumber());
        } else {
            cid.setType(CidType.passeport);
            cid.setNumber(data.getIdPaperNumber());
        }
        dto.setCid(cid);
    }

    private static String formatPhone(String phone) {
        if (phone == null || phone.isBlank()) return null;
        return phone.startsWith("+") ? phone : "+" + phone;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }


}