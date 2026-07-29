package com.galsendevs.bulkservice;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication(scanBasePackages = "com.galsendevs")
@EntityScan(basePackages = "com.galsendevs.bulkservice.entities")
@EnableFeignClients
public class BulkServiceApplication {

        public static void main(String[] args) {
            SpringApplication.run(BulkServiceApplication.class, args);
        }
}
