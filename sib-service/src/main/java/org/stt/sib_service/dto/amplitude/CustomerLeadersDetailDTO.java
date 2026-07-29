package org.stt.sib_service.dto.amplitude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.stt.sib_service.service.amplitude.TokenService;


@AllArgsConstructor
@Getter
@Setter
public class CustomerLeadersDetailDTO {
    private final TokenService aliasService;
    private int statusCode;
    private String customerNumber;
    private String customerName;
    private String leaderCode;
    private String leaderName;
    private String leaderType;
    private String leaderPosition;
    private String telephone;
    private int orderNumber;
   // private String lastName;
   // private String firstName;
    private String nomRepresentant;
    private String prenomRepresentant;
    private int nationalityCode;
    private String nationalityDesignation;

    public CustomerLeadersDetailDTO(TokenService aliasService) {
        this.aliasService = aliasService;
    }
    public void getCustomerLeadersDetailDTO(JSONObject responseJson) throws JSONException {


        JSONObject detailFlow = responseJson.getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerLeadersDetailResponseFlow");



        if(!detailFlow.getJSONObject("getCustomerLeadersDetailResponse").isNull("leaderDetail")){
            JSONObject leaderDetail = detailFlow
                    .getJSONObject("getCustomerLeadersDetailResponse")
                    .getJSONObject("leaderDetail");

            String firstName = leaderDetail.getString("firstName");
            String lastName = leaderDetail.getString("lastName");
            customerName = firstName + " " + lastName;

            JSONObject identifier = leaderDetail
                    .getJSONObject("identifier");

            JSONObject customer = identifier
                    .getJSONObject("customer");
            customerNumber = customer.getString("customerNumber");

            JSONObject leader = identifier.getJSONObject("leader");
            leaderCode = leader.getString("leaderCode");
            leaderName = leader.getString("name");

            leaderType = identifier.getString("leaderType");
            leaderPosition = identifier.getString("leaderPosition");

            orderNumber = leaderDetail.getInt("orderNumber");
            prenomRepresentant = leaderDetail.getString("lastName");
            nomRepresentant = leaderDetail.getString("firstName");

            JSONObject nationality = leaderDetail.getJSONObject("nationality");
            nationalityCode = nationality.getInt("code");
            nationalityDesignation = nationality.getString("designation");
        }
    }
}
