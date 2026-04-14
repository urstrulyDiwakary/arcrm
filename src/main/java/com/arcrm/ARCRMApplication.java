package com.arcrm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication(scanBasePackages = "com.arcrm")
@EnableAsync
public class ARCRMApplication {
    public static void main(String[] args) {
        SpringApplication.run(ARCRMApplication.class, args);
    }
}