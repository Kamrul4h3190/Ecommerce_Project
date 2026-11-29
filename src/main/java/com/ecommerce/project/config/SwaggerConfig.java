package com.ecommerce.project.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI(){
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT Bearer Token");

        SecurityRequirement bearerRequirement = new SecurityRequirement()
                .addList("Bearer Authentication");
        return new OpenAPI()
                .info(new Info()
                        .title("SpringBoot E-Commerce API")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Md. Kamrul")
                                .email("kamrul4h3190@gmail.com")
                                .url("https://github.com/Kamrul4h3190/Ecommerce_Project"))
                        )
                .externalDocs(new ExternalDocumentation()
                        .description("Live FrontEnd React App")
                        .url("https://steady-douhua-d619a3.netlify.app"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",bearerScheme))
                .addSecurityItem(bearerRequirement);
    }
}
