package com.example.smart_ops_platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableScheduling
@SpringBootApplication
public class SmartOpsPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartOpsPlatformApplication.class, args);
    }

}
