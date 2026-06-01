package org.firstprfoundation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "fpr.cors")
public record FprCorsProperties(List<String> allowedOrigins) {
}
