package com.crishof.cicd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SpringCicdApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringCicdApplication.class, args);
    }

}
