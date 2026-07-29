package org.stt.sib_service.dto.amplitude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import java.time.LocalDate;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CustomerAuthDTO {

    public String codeMembreParticipant;
    public String devise = "XOF";
    public String nomClient;
    public String paysResidence;
    public String ibanClient;
    public String otherClient;
    public String msgId = ("MSNB014" + LocalDate.now().toString().replaceAll("-", "") + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20));
    private String endToEndId;
    private String resultatVerification = "true";
    private String codeRaison = null;
    public String systemeIdentification;
    public String numeroIdentification;
    public String numeroRccmClient;
    public String dateNaissance;
    public String paysNaissance;
    public String villeNaissance;
    public String typeCompte = "CACC";
    public String typeClient;
    public String villeClient;
    public String adresseComplete;

    public void getCustomerAuthDTO(JSONObject amplitudeResponse) throws JSONException {

        System.out.println("aaaaaaaaaa: " + amplitudeResponse);


        int statusCode = Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("responseStatus").get("statusCode").toString());

        System.out.println("dddddddddddd : " + amplitudeResponse);

        if (statusCode == -1) {

            return;
        }


        int customerType = Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .get("customerType").toString());


        nomClient = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse").get("nameToReturn").toString();


        paysResidence = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("countryOfResidence")
                .get("code").toString();
        paysResidence = mapCountryCode(paysResidence);


       JSONArray adressArray =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("addressesDetail")
                .getJSONArray("customerAddressDetail");
        for (int i=0; i<adressArray.length(); i++){

            JSONObject emailObjet = (JSONObject) adressArray.get(i);
            if(emailObjet.getJSONObject("addressFormat").get("code").toString().equals("EM")){

               String emailClient = emailObjet.get("emailAddress").toString();

            }
            else if(emailObjet.getJSONObject("addressFormat").get("code").toString().equals("GE")){

                adresseComplete = emailObjet.get("addressLine1").toString();
                villeClient = emailObjet.get("city").toString();

            }
        }


        //TODO adresse client

        if (customerType == 1) {

            typeClient = "P";
            String typePiece = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("idPaper")
                    .getJSONObject("type")
                    .get("code").toString();

            if (typePiece.equals("00001")) {
                numeroIdentification = amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("nationalIdentifier").toString();

                systemeIdentification = "NIDN";
            } else {
                numeroIdentification = amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("idPaperNumber").toString();
                systemeIdentification = "CCPT";
            }


            dateNaissance = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthDate").toString();

            dateNaissance = dateNaissance.substring(0, 10);

            paysNaissance = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .getJSONObject("birthCountry")
                    .get("code").toString();
            paysNaissance = mapCountryCode(paysNaissance);

            villeNaissance = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthCity").toString();

        } else {

            typeClient = "B";
            numeroIdentification = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("corporateId")
                    .get("taxIdentityNumber").toString();
            systemeIdentification = "TXID";


         /*   numeroRccmClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("legalInformation")
                    .get("tradeRegisterNumber").toString();*/

        }
    }

    public String mapCountryCode(String code) {

        if (code == null) {
            throw new IllegalArgumentException("Le code pays est nul");
        }

        switch (code) {
            case "854":
                return "BF";
            case "204":
                return "BJ";
            case "384":
                return "CI";
            case "624":
                return "GW";
            case "466":
                return "ML";
            case "562":
                return "NE";
            case "686":
                return "SN";
            case "768":
                return "TG";
            case "266":
                return "GA";
            case "250":
                return "FR";
            case "124":
                return "CA";
            case "756":
                return "CH";
            case "156":
                return "CN";
            case "120":
                return "CM";
            case "132":
                return "CV";
            case "724":
                return "ES";
            case "826":
                return "GB";
            case "840":
                return "US";
            default:
                throw new IllegalArgumentException("Le code pays est invalide : " + code);
        }
    }

}