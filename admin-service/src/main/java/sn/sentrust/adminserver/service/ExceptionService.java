package sn.sentrust.adminserver.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.common.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ExceptionService {

    public String handleError(Exception e, String method,String url) {
        Map<String, Object> repError = new HashMap<>();
        repError.put("error", e.getMessage());
        repError.put("method", method);
        if(StringUtils.isNotBlank(url)) {
            repError.put("url", url);
        }

        try {
            return new ObjectMapper().writeValueAsString(repError);
        } catch (JsonProcessingException ex) {
            return e.getMessage();
        }
    }

}
