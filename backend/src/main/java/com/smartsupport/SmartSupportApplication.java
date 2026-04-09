package com.smartsupport;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SmartSupportApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartSupportApplication.class, args);
    }
}
