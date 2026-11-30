package com.finance.config;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;


@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "Finance Dashboard API",
                version     = "1.0.0",
                description = "Role-based finance data processing backend. " +
                        "Login via POST /auth/login to get a Bearer token, " +
                        "then click 'Authorize' above.",
                contact     = @Contact(name = "Finance Team", email = "dev@finance.com")
        ),
        servers = {
                @Server(url = "/api", description = "Local development server")
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name         = "bearerAuth",
        type         = SecuritySchemeType.HTTP,
        scheme       = "bearer",
        bearerFormat = "JWT",
        in           = SecuritySchemeIn.HEADER,
        description  = "Paste your JWT token here (without 'Bearer ' prefix)"
)
public class OpenApiConfig {
}