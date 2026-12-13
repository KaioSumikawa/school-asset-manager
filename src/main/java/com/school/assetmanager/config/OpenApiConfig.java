package com.school.assetmanager.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "School Asset Manager API",
                version = "v1",
                description = "API para gerenciamento de dispositivos, responsáveis e empréstimos escolares."))
public class OpenApiConfig {
}
