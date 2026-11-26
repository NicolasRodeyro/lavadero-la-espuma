package com.laespuma.lavadero;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LavaderoApplication {

    public static void main(String[] args) {
        SpringApplication.run(LavaderoApplication.class, args);
    }
}
