package com.finmate.global.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

	private static final String JWT_SCHEME_NAME = "JWT-Authentication";

	@Bean
	public OpenAPI openAPI() {
		Components components = new Components()
			.addSecuritySchemes(JWT_SCHEME_NAME, new SecurityScheme()
				.name(JWT_SCHEME_NAME)
				.type(SecurityScheme.Type.HTTP)
				.scheme("bearer")
				.bearerFormat("JWT"));

		return new OpenAPI()
			.info(new Info()
				.title("FINMATE API")
				.description("FINMATE 메인 서버 API 명세서")
				.version("v1"))
			.servers(List.of(new Server().url("/")))
			.addSecurityItem(new SecurityRequirement().addList(JWT_SCHEME_NAME))
			.components(components);
	}
}
