package org.stt.sib_service.dto.amplitude;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

public class AccountDetailsDTO {
    public String codeAgence;

    public String numeroCompte;
    public String iban;
    public String intitule;
    public String accountKey;
    public String dateOuvertureCompte;
    public Boolean compteFerme;
    public Double solde;

    public void getAccountDetail(JSONObject jsonAccountDetail) throws JSONException {
        System.out.println("ffffffff :" +jsonAccountDetail.toString());

        codeAgence = jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .getJSONObject("branch").get("code").toString();

        numeroCompte = jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .get("accountNumber").toString();


        intitule = jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .get("accountDesignation").toString();

        dateOuvertureCompte = jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .get("openingDate").toString();
        dateOuvertureCompte = dateOuvertureCompte.substring(0,10);

        accountKey = jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .get("accountKey").toString();

        iban = "SN08SN169"+ codeAgence + "0" + numeroCompte + accountKey;

        solde = Double.parseDouble(jsonAccountDetail.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse")
                .get("accountingBalance").toString());


    }


}

