package com.ecommerce.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.ecommerce")
@EntityScan(basePackages = "com.ecommerce.common.entity")
@EnableJpaRepositories(basePackages = "com.ecommerce")
public class NovaKartApplication {
    public static void main(String[] args) {
        SpringApplication.run(NovaKartApplication.class, args);
    }
}
