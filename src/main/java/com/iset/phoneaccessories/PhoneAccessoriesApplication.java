package com.iset.phoneaccessories;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PhoneAccessoriesApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhoneAccessoriesApplication.class, args);
    }

}
