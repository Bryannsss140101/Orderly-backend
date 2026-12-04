package com.ordearly.ordearly.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI ordearlyOpenAPI() {
        String esquemaJwt = "bearerAuth";
        return new OpenAPI()
                .info(new Info().title("Ordearly API").version("v1"))
                .components(new Components().addSecuritySchemes(esquemaJwt,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(esquemaJwt));
    }
}
