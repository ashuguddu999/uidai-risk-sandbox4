package com.uidai.risk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class RiskSandboxApplication {
    public static void main(String[] args) {
        SpringApplication.run(RiskSandboxApplication.class, args);
    }
}