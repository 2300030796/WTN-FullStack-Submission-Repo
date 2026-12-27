package com.wtn.capstone.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class CapstoneEurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapstoneEurekaApplication.class, args);
    }
}
