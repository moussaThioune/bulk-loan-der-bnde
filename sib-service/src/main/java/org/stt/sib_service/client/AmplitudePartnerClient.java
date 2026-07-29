package org.stt.sib_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "amplitude-client-v2")
public interface AmplitudePartnerClient {

    @PostMapping("/partners/stt-bulkloan/amplitude/account/detail")
    String getAccountDetail(
            @RequestHeader("Authorization") String bearerToken,
            @RequestBody Map<String, Object> requestBody
    );


}
