package com.wtn.swagger;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Student Management REST API",
                version = "1.0.0",
                description = "Wipro TalentNext Full Stack Exercise 6 - Springdoc OpenAPI / Swagger Documentation",
                contact = @Contact(name = "WTN Student", email = "student@wtn.edu")
        )
)
public class SwaggerOpenApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SwaggerOpenApiApplication.class, args);
    }
}
