package com.galsendevs.fichetransmissionservice;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.galsendevs")
@EntityScan(basePackages = "com.galsendevs.fichetransmissionservice.entite")
@EnableFeignClients
@EnableDiscoveryClient
public class FicheTransmissionServiceApplication {

        public static void main(String[] args) {
            SpringApplication.run(FicheTransmissionServiceApplication.class, args);
        }
}
