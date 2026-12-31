package com.bloom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BloomApplication {

    public static void main(String[] args) {
        SpringApplication.run(BloomApplication.class, args);
    }
}
