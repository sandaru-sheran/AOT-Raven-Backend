package com.aotr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.boot.context.properties.ConfigurationPropertiesScan
public class AotrApplication {

    public static void main(String[] args) {
        SpringApplication.run(AotrApplication.class, args);
    }
}
