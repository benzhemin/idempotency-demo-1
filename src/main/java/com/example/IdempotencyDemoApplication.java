package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.example.idempotency",
    "com.example.payment",
    "com.example"
})
public class IdempotencyDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdempotencyDemoApplication.class, args);
    }
}
