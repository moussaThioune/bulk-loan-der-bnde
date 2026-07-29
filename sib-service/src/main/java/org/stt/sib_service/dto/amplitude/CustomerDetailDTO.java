package org.stt.sib_service.dto.amplitude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.stt.sib_service.enums.CategorieClient;
import org.stt.sib_service.exception.AliasNotFoundException;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
public class CustomerDetailDTO {


    //private final AliasTokenService aliasService;
    public String participant = "SNB014";
    public int statusCode;
    public String customerCode;
    public String branchCode;
    public String branchName;
    public int customerType; //1 = particulier, 2 entreprise, 3 entreprise individuelle
    public String genreClient;

    public String nomClient;
    public String nationaliteClient;
    public String libelleNationaliteClient;
    public String paysResidenceClient;
    public String libellePaysResidenceClient;
    public String dateOuvertureCompte;
    public String iban;

    public String categorieClient;

    //Pour les personne morales
    public String codeStatutJuridique;
    public String libelleStatutJuridique;
    public String denominationSociale;
    public String raisonSociale;
    public String identificationFiscale;
    public String identificationRccm;
    public String dateDelivranceRccm;
    public String lieuDelivranceRccm;
    public String telephoneClient;
    public String codeActivite;
    public String emailClient;
    //Representant personne morale
    public String telephoneRepresentantClient;
    public String nomRepresentantClient;
    public String typePiece;
    public String designationPiece;
    public String identificationNationaleClient;
    public String dateNaissanceClient;
    public String paysNaissanceClient;
    public String libellePaysNaissanceClient;
    public String villeNaissanceClient;
    public String nomeMere;


    public String typeCompte;


    public String typeAlias;

    public String valeurAlias;

    public String devis;


    // Liste des leaders pour B ou P
    private List<CustomerLeaderDTO> leaders;
    public String villeClient;
    public String categorieEntreprise;
    public String numeroPassport;
    public Boolean preconfirmation = false;
    public String adresseClient; //TODO à récperer
    public String codePostaleClient = "00221"; //TODO à récuperer

    public CustomerDetailDTO() {}

     // Les deatils du client via son customerCode
    public void getCustomerDetailByCustomerCode(JSONObject amplitudeResponse) throws JSONException {

        statusCode =  Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("responseStatus").get("statusCode").toString());

        if (statusCode == -1){
            throw new AliasNotFoundException("Amplitude error: "+ amplitudeResponse);
        }

        customerType =  Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .get("customerType").toString());

        codeActivite = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("reportingAttributes")
                .getJSONObject("activityFieldCode")
                .get("code").toString();


        nomClient =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse").get("nameToReturn").toString();

        String nationalityCode =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("nationalityCode")
                .get("code").toString();
        nationaliteClient = mapCountryCode(nationalityCode);

        paysResidenceClient =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("countryOfResidence")
                .get("code").toString();
        paysResidenceClient = mapCountryCode(paysResidenceClient);

        libellePaysResidenceClient =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("countryOfResidence")
                .get("designation").toString();

        customerCode =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse").get("customerCode").toString();


        Object customerPhoneNumber = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("phoneNumbers")
                .get("customerPhoneNumber");
        if(customerPhoneNumber instanceof JSONArray){
            JSONArray phoneJsonArray =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("phoneNumbers")
                    .getJSONArray("customerPhoneNumber");

            for (int i = 0; i < phoneJsonArray.length(); i++) {
                JSONObject phoneObject = (JSONObject) phoneJsonArray.get(i);
                String phoneTypeCode = phoneObject.getJSONObject("phoneType").get("code").toString();
                telephoneClient = phoneObject.get("phoneNumber").toString();

                if (categorieClient != null && phoneTypeCode.equals("004") && categorieClient.equals(CategorieClient.P.toString())) {
                    telephoneClient = phoneObject.get("phoneNumber").toString();
                }

                if (!telephoneClient.startsWith("+")) {
                    telephoneClient = "+" + telephoneClient;
                }
            }


        } else {
            telephoneClient =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("phoneNumbers")
                    .getJSONObject("customerPhoneNumber")
                    .get("phoneNumber").toString();

            if (telephoneClient.charAt(0) != '+'){
                telephoneClient = "+"+telephoneClient;
            }

        }

        Object customerAddressDetail =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("addressesDetail")
                .get("customerAddressDetail");
        if(customerAddressDetail instanceof JSONArray) {
            JSONArray adressArray =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("addressesDetail")
                    .getJSONArray("customerAddressDetail");
            for (int i = 0; i < adressArray.length(); i++) {

                JSONObject emailObjet = (JSONObject) adressArray.get(i);
                if (emailObjet.getJSONObject("addressFormat").get("code").toString().equals("EM")) {

                    emailClient = emailObjet.get("emailAddress").toString();

                } else if (emailObjet.getJSONObject("addressFormat").get("code").toString().equals("GE")) {

                    adresseClient = emailObjet.get("addressLine1").toString();
                    villeClient = emailObjet.get("city").toString();

                }
            }
        }
        else {
            adresseClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("addressesDetail")
                    .getJSONObject("customerAddressDetail").get("addressLine1").toString();


            JSONObject addressObject = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("addressesDetail")
                    .getJSONObject("customerAddressDetail");

            adresseClient = addressObject.get("addressLine1").toString();
            villeClient = addressObject.get("city").toString();

        }




        //TODO adresse client
        System.out.println("HHHHH ------------------> 1 "+customerType+" "+codeActivite);
        if (customerType == 1) {
            categorieClient = "P";
            String titleCode = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("titleCode")
                    .get("code").toString();

            if (titleCode.equals("01")) {
                genreClient = "1";
            } else if (titleCode.startsWith("02") || titleCode.startsWith("03")) {
                genreClient = "2";
            }
            else{
                //C'est une societé
               // throw new AliasNotFoundException("Le title code "+titleCode+" n'est pas pris en compte");
            }

            typePiece = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("idPaper")
                    .getJSONObject("type")
                    .get("code").toString();

            designationPiece = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("idPaper")
                    .getJSONObject("type")
                    .get("designation").toString();

            if(typePiece.startsWith("00001")){
                identificationNationaleClient =  amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("nationalIdentifier").toString();
            }
            else {
                numeroPassport = amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("idPaperNumber").toString();
            }

            dateNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthDate").toString();

            dateNaissanceClient = dateNaissanceClient.substring(0,10);

            paysNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .getJSONObject("birthCountry")
                    .get("code").toString();
            paysNaissanceClient = mapCountryCode(paysNaissanceClient);

            villeNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthCity").toString();

            nomeMere = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("otherAttributes")
                    .get("holderMotherName").toString();

        }
        else if (customerType == 2 || customerType == 3) {

            String economicAgentCode = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("reportingAttributes")
                    .getJSONObject("economicAgentCode")
                    .get("code").toString();

            denominationSociale = nomClient;
            raisonSociale = nomClient;

            JSONObject corporateSpecInfoJSONObject = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo");
            if(!corporateSpecInfoJSONObject.isNull("corporateId")) {
                if(!corporateSpecInfoJSONObject.getJSONObject("corporateId").isNull("taxIdentityNumber")) {
                    identificationFiscale = corporateSpecInfoJSONObject.getJSONObject("corporateId").getString("taxIdentityNumber");
                }
            }
            if(!corporateSpecInfoJSONObject.isNull("legalInformation")) {
                if(!corporateSpecInfoJSONObject.getJSONObject("legalInformation").isNull("tradeRegisterNumber")) {
                    identificationRccm = corporateSpecInfoJSONObject.getJSONObject("legalInformation").getString("tradeRegisterNumber");
                }
            }

            libelleStatutJuridique = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("corporateGeneralInfo")
                    .getJSONObject("legalFormCode")
                    .get("designation").toString();

            codeStatutJuridique = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("corporateGeneralInfo")
                    .getJSONObject("legalFormCode")
                    .get("code").toString();

            codeStatutJuridique = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("corporateGeneralInfo")
                    .getJSONObject("legalFormCode")
                    .get("code").toString();

            dateDelivranceRccm = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("legalInformation")
                    .get("deliveryDateOfTradeRegister").toString();

            lieuDelivranceRccm = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo")
                    .getJSONObject("legalInformation")
                    .get("tradeRegisterDeliveryPlace").toString();

            branchCode = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("generalAttributes")
                    .getJSONObject("branchCode")
                    .get("code").toString();

            branchName = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("generalAttributes")
                    .getJSONObject("branchCode")
                    .get("designation").toString();

            if(customerType == 3 && (codeActivite.equals("G46") || codeActivite.equals("G47") || codeActivite.equals("G48"))){
                System.out.println("HHHHH ------------------> 2");
                categorieClient = "C";
                preconfirmation = false;
            }
            else if (customerType == 2 && "2310".equals(economicAgentCode)){
                System.out.println("HHHHH ------------------> 3");
                categorieClient = "G";
            }
            else {
                System.out.println("HHHHH ------------------> B");
                categorieClient = "B";
            }
        }
    }


    public void getCustomerDetail(JSONObject amplitudeResponse) throws JSONException {
        System.out.println("aaaaaaaaaa: " + amplitudeResponse);


        statusCode =  Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("responseStatus").get("statusCode").toString());

        if (statusCode == -1){
            throw new AliasNotFoundException("Amplitude error: "+ amplitudeResponse);
        }

        customerType =  Integer.parseInt(amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .get("customerType").toString());

        codeActivite = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("reportingAttributes")
                .getJSONObject("activityFieldCode")
                .get("code").toString();


        nomClient =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse").get("nameToReturn").toString();

        String nationalityCode =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("nationalityCode")
                .get("code").toString();
        nationaliteClient = mapCountryCode(nationalityCode);

        paysResidenceClient =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("situation")
                .getJSONObject("countryOfResidence")
                .get("code").toString();
        paysResidenceClient = mapCountryCode(paysResidenceClient);

        customerCode =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse").get("customerCode").toString();


        Object customerPhoneNumber = amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("phoneNumbers")
                .get("customerPhoneNumber");
        if(customerPhoneNumber instanceof JSONArray){
            JSONArray phoneJsonArray =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("phoneNumbers")
                    .getJSONArray("customerPhoneNumber");

            for (int i = 0; i < phoneJsonArray.length(); i++) {
                JSONObject phoneObject = (JSONObject) phoneJsonArray.get(i);
                String phoneTypeCode = phoneObject.getJSONObject("phoneType").get("code").toString();
                telephoneClient = phoneObject.get("phoneNumber").toString();

                if (categorieClient != null && phoneTypeCode.equals("004") && categorieClient.equals(CategorieClient.P.toString())) {
                    telephoneClient = phoneObject.get("phoneNumber").toString();
                }

                if (!telephoneClient.startsWith("+")) {
                    telephoneClient = "+" + telephoneClient;
                }
            }


        } else {
            telephoneClient =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("phoneNumbers")
                    .getJSONObject("customerPhoneNumber")
                    .get("phoneNumber").toString();

            if (telephoneClient.charAt(0) != '+'){
                telephoneClient = "+"+telephoneClient;
            }

        }



        Object customerAddressDetail =  amplitudeResponse.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow")
                .getJSONObject("getCustomerDetailResponse")
                .getJSONObject("addressesDetail")
                .get("customerAddressDetail");
        if(customerAddressDetail instanceof JSONArray) {
            JSONArray adressArray =  amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("addressesDetail")
                    .getJSONArray("customerAddressDetail");
            for (int i = 0; i < adressArray.length(); i++) {

                JSONObject emailObjet = (JSONObject) adressArray.get(i);
                if (emailObjet.getJSONObject("addressFormat").get("code").toString().equals("EM")) {

                    emailClient = emailObjet.get("emailAddress").toString();

                } else if (emailObjet.getJSONObject("addressFormat").get("code").toString().equals("GE")) {

                    adresseClient = emailObjet.get("addressLine1").toString();
                    villeClient = emailObjet.get("city").toString();

                }
            }
        }
        else {
            adresseClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("addressesDetail")
                    .getJSONObject("customerAddressDetail").get("addressLine1").toString();
        }


        if (customerType == 1) {
            categorieClient = "P";
            String titleCode = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("titleCode")
                    .get("code").toString();

            if (titleCode.equals("01")) {
                genreClient = "1";
            } else if (titleCode.startsWith("02") || titleCode.startsWith("03")) {
                genreClient = "2";
            }

            else{
                //C'est une societé
                //throw new AliasNotFoundException("Le title code "+titleCode+" n'est pas pris en compte");
            }

            typePiece = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("idPaper")
                    .getJSONObject("type")
                    .get("code").toString();

            if(typePiece.startsWith("00001")){
                identificationNationaleClient =  amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("nationalIdentifier").toString();
            }
            else {
                numeroPassport = amplitudeResponse.getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("getCustomerDetailResponseFlow")
                        .getJSONObject("getCustomerDetailResponse")
                        .getJSONObject("specificInformation")
                        .getJSONObject("individualSpecInfo")
                        .getJSONObject("idPaper")
                        .get("idPaperNumber").toString();
            }

            dateNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthDate").toString();

            dateNaissanceClient = dateNaissanceClient.substring(0,10);

            paysNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .getJSONObject("birthCountry")
                    .get("code").toString();
            paysNaissanceClient = mapCountryCode(paysNaissanceClient);

            villeNaissanceClient = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("birth")
                    .get("birthCity").toString();

            nomeMere = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("individualSpecInfo")
                    .getJSONObject("otherAttributes")
                    .get("holderMotherName").toString();
        }
        else if(customerType == 3 && codeActivite.equals("G46") && codeActivite.equals("G47") && codeActivite.equals("G48")){
            categorieClient = "C";
            denominationSociale = nomClient;
            raisonSociale = nomClient;

            JSONObject corporateSpecInfoJSONObject = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo");
            if(!corporateSpecInfoJSONObject.isNull("corporateId")) {
                if(!corporateSpecInfoJSONObject.getJSONObject("corporateId").isNull("taxIdentityNumber")) {
                    identificationFiscale = corporateSpecInfoJSONObject.getJSONObject("corporateId").getString("taxIdentityNumber");
                }
            }
            if(!corporateSpecInfoJSONObject.isNull("legalInformation")) {
                if(!corporateSpecInfoJSONObject.getJSONObject("legalInformation").isNull("tradeRegisterNumber")) {
                    identificationRccm = corporateSpecInfoJSONObject.getJSONObject("legalInformation").getString("tradeRegisterNumber");
                    dateDelivranceRccm = corporateSpecInfoJSONObject.getJSONObject("legalInformation").getString("deliveryDateOfTradeRegister");
                    lieuDelivranceRccm = corporateSpecInfoJSONObject.getJSONObject("legalInformation").getString("tradeRegisterDeliveryPlace");
                }
            }

            branchCode = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("generalAttributes")
                    .getJSONObject("branchCode")
                    .get("code").toString();

            branchName = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("generalAttributes")
                    .getJSONObject("branchCode")
                    .get("designation").toString();



            preconfirmation = false;

        } else if(customerType == 2){
            categorieClient = "B";
            denominationSociale = nomClient;
            raisonSociale = nomClient;

            JSONObject corporateSpecInfoJSONObject = amplitudeResponse.getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getCustomerDetailResponseFlow")
                    .getJSONObject("getCustomerDetailResponse")
                    .getJSONObject("specificInformation")
                    .getJSONObject("corporateSpecInfo");
            if(!corporateSpecInfoJSONObject.isNull("corporateId")) {
                if(!corporateSpecInfoJSONObject.getJSONObject("corporateId").isNull("taxIdentityNumber")) {
                    identificationFiscale = corporateSpecInfoJSONObject.getJSONObject("corporateId").getString("taxIdentityNumber");
                }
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




