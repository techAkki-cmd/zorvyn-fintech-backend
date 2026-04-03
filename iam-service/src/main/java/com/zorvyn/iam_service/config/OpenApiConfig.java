package com.zorvyn.iam_service.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Zorvyn IAM Service API",
                version = "1.0",
                description = "Identity and Access Management endpoints for the Zorvyn Fintech platform.",
                contact = @Contact(
                        name = "Arijit Ajay Kumar",
                        email = "arijit@example.com"
                )
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth") // This applies the lock icon to your endpoints
        }
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT authentication. Paste your token here without the 'Bearer ' prefix.",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}