package org.example.presentation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = "org.example")
@EntityScan(basePackages = "org.example.infrastructure.persistence.entity")
@EnableJpaRepositories(basePackages = "org.example.infrastructure.repository.jpa")
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
