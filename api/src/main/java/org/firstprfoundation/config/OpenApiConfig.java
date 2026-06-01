package org.firstprfoundation.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI fprOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("First PR Foundation API")
                        .description("Headless CMS REST API for programs, announcements, FAQs, and banners.")
                        .version("0.1.0")
                        .contact(new Contact().name("First PR Foundation (demo)")))
                .components(new Components().addSecuritySchemes(
                        "bearer-jwt",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Keycloak realm access token")));
    }
}
