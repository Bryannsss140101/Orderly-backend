package com.ordearly.ordearly.seguridad.infrastructure;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.cors")
public record CorsProperties(List<String> allowedOrigins, List<String> allowedMethods,
        List<String> allowedHeaders, boolean allowCredentials) {}
