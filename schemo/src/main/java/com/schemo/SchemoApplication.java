package com.schemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Schemo entry point.
 * Bootstraps the Spring context, component scanning the com.schemo packages.
 */
@SpringBootApplication
public class SchemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchemoApplication.class, args);
    }
}
