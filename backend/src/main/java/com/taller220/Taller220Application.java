package com.taller220;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class Taller220Application {

    public static void main(String[] args) {
        SpringApplication.run(Taller220Application.class, args);
    }
}
