package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI petSaludOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Clínica PetSalud - API REST Backend (OpenAPI & HATEOAS)")
                        .description("API RESTful hipermedia (HATEOAS) para la gestión integral de Clínica Veterinaria PetSalud: citas, expedientes médicos, mascotas, inventario, ventas, recompensas y notificaciones. Protegida con Spring Security 6, JWT y RBAC (CLIENTE, VETERINARIO, ADMIN).")
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("Víctor Venegas Lindzay - PetSalud")
                                .email("contacto@petsalud.cl"))
                        .license(new License().name("Apache 2.0").url("https://spring.io")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Ingrese su token JWT obtenido mediante /api/auth/login")));
    }
}
