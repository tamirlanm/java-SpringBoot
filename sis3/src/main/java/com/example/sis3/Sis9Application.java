package com.example.sis3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class Sis9Application {

    public static void main(String[] args) {
        SpringApplication.run(Sis9Application.class, args);
    }

}
