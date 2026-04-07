package com.sccon.geospatialtest.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Geospatial API",
                version = "1.0",
                description = "REST API for person management"
        )
)
public class OpenApiConfig {
}
