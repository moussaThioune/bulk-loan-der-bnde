package com.galsendevs.gatewayserver.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SwaggerAggregationController {

    @Value("${app.eureka.service.name}")
    private String eurekaServiceName;
    @Value("${app.gateway.service.name}")
    private String gatewayServiceName;

    private final Environment environment;
    private final DiscoveryClient discoveryClient;

    public SwaggerAggregationController(Environment environment, DiscoveryClient discoveryClient) {
        this.environment = environment;
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/v3/api-docs/swagger-config")
    public Map<String, Object> swaggerConfig() {
        List<Map<String, String>> urls = new ArrayList<>();

        discoveryClient.getServices().stream()
                .filter(service ->
                        !service.equalsIgnoreCase(environment.getProperty("spring.application.name"))
                        &&  !service.equalsIgnoreCase(eurekaServiceName)
                ) // on évite la Gateway elle-même
                .forEach(service -> {
                    Map<String, String> swaggerUrl = new HashMap<>();
                    swaggerUrl.put("name", service);
                    swaggerUrl.put("url", "/" + service + "/v3/api-docs");
                    swaggerUrl.put("swaggerVersion", "3.0");
                    urls.add(swaggerUrl);
                });

        Map<String, Object> result = new HashMap<>();
        result.put("urls", urls);
        return result;
    }


    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "OK");
        result.put("author", "Mara");
        return result;
    }
}
