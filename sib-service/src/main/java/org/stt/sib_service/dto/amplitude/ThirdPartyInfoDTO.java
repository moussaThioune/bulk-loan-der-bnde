package org.stt.sib_service.dto.amplitude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.stt.sib_service.service.amplitude.TokenService;

@AllArgsConstructor
@Getter
@Setter
public class ThirdPartyInfoDTO {
    private final TokenService aliasService;
    private String personneAContacter;
    private String nomClient;
    private String preNomClient;
    private String dateDernierModif;
    private String dernierUserModif;
    private String informationTiersIndividuel;
    private String dateNaissanceTiers;
    private String villeNaissanceTiers;
    private String paysNaissanceTiers;
    private String libellePaysNaissanceTiers;
    private String nationalite;
    private String libellePaysNationalite;
    private String paysResidence;
    private String libellePaysResidence;
    private String situationMatrimoniale;
    private String typePiece;
    private String designationPiece;
    private String numeroPiece;
    private String nomMere;
    private String telephoneRepresentantClient;
    private String sex;

    public ThirdPartyInfoDTO(TokenService aliasService) {
        this.aliasService = aliasService;
    }
    public void  getThirdPartyInfoDTO(JSONObject amplitudeResponse) throws JSONException {
        JSONObject root = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getThirdPartyDetailResponseFlow");

        JSONObject response = root.getJSONObject("getThirdPartyDetailResponse");
        JSONObject individualInfo = response
                .getJSONObject("thirdPartyInformation")
                .getJSONObject("individualThirdPartyInformation");

        nationalite = response
                .getJSONObject("thirdPartySituation")
                .getJSONObject("nationality")
                .getString("code");
        nationalite = mapCountryCode(nationalite);

        libellePaysNationalite = response
                .getJSONObject("thirdPartySituation")
                .getJSONObject("nationality")
                .getString("designation");

        if(!response.getJSONObject("thirdPartySituation").isNull("countryOfResidence")){
            paysResidence = response
                    .getJSONObject("thirdPartySituation")
                    .getJSONObject("countryOfResidence")
                    .getString("code");
            paysResidence = mapCountryCode(paysResidence);

            libellePaysResidence = response
                    .getJSONObject("thirdPartySituation")
                    .getJSONObject("countryOfResidence")
                    .getString("designation");
        }



        personneAContacter = response
                .getJSONObject("monitoring")
                .getJSONObject("contactUser")
                .getString("code");

        nomClient = response
                .getJSONObject("thirdParty")
                .getString("displayedName");

        // Choix du prénom selon disponibilité
        if (root.has("lastName")) {
            this.preNomClient = root.getString("lastName");
        } else if (root.has("titleCode")) {
            this.preNomClient = root
                    .getJSONObject("titleCode")
                    .getJSONObject("code")
                    .getString("designation");
        }

        sex = individualInfo
                .getJSONObject("birthInformation")
                .getString("holderSex");

        dateNaissanceTiers = individualInfo
                .getJSONObject("birthInformation")
                .getString("birthDate");

        villeNaissanceTiers = individualInfo
                .getJSONObject("birthInformation")
                .getString("birthCity");

        paysNaissanceTiers = individualInfo
                .getJSONObject("birthInformation")
                .getJSONObject("birthCountry")
                .getString("code");
        paysNaissanceTiers = mapCountryCode(paysNaissanceTiers);

        libellePaysNaissanceTiers = individualInfo
                .getJSONObject("birthInformation")
                .getJSONObject("birthCountry")
                .getString("designation");

        situationMatrimoniale = individualInfo
                .getJSONObject("situationInformation")
                .getJSONObject("familyStatus")
                .getString("designation");

        typePiece = individualInfo
                .getJSONObject("idPaperInformation")
                .getJSONObject("type")
                .getString("code");

        designationPiece = individualInfo
                .getJSONObject("idPaperInformation")
                .getJSONObject("type")
                .getString("designation");

        numeroPiece = individualInfo
                .getJSONObject("idPaperInformation")
                .getString("idPaperNumber");


        nomMere = individualInfo
                .getJSONObject("birthInformation")
                .getString("holderMotherName");

        nomMere = individualInfo
                .getJSONObject("birthInformation")
                .getString("holderMotherName");

        Object customerPhoneNumber = response
                .getJSONObject("phoneNumbersList")
                .get("thirdPartyPhoneNumber");
        if(customerPhoneNumber instanceof JSONArray){
            JSONArray phoneJsonArray =  response
                    .getJSONObject("phoneNumbersList")
                    .getJSONArray("thirdPartyPhoneNumber");
            for (int i = 0; i < phoneJsonArray.length(); i++) {
                JSONObject phoneObject = (JSONObject) phoneJsonArray.get(i);
                String phoneTypeCode = phoneObject.getJSONObject("phoneType").get("code").toString();
                telephoneRepresentantClient = phoneObject.get("phoneNumber").toString();
                if (!telephoneRepresentantClient.startsWith("+")) {
                    telephoneRepresentantClient = "+" + telephoneRepresentantClient;
                }
            }
        } else {
            telephoneRepresentantClient = response
                    .getJSONObject("phoneNumbersList")
                    .getJSONObject("thirdPartyPhoneNumber")
                    .get("phoneNumber").toString();
            if (telephoneRepresentantClient.charAt(0) != '+'){
                telephoneRepresentantClient = "+"+telephoneRepresentantClient;
            }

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

