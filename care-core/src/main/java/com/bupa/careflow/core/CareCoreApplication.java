package com.bupa.careflow.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CareCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareCoreApplication.class, args);
    }
}
