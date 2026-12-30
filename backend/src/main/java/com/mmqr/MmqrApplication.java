package com.mmqr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.mmqr", "com.mmqr.mall"})
public class MmqrApplication {

    public static void main(String[] args) {
        SpringApplication.run(MmqrApplication.class, args);
    }
}
