package com.finmate.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import com.finmate.global.auth.handler.CustomAccessDeniedHandler;
import com.finmate.global.auth.handler.CustomAuthenticationEntryPoint;
import com.finmate.global.enums.SecurityPermitPath;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final CorsConfigurationSource corsConfigurationSource;
	private final CustomAuthenticationEntryPoint authenticationEntryPoint;
	private final CustomAccessDeniedHandler accessDeniedHandler;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
			// JWT 기반 stateless API라 세션·폼 로그인·CSRF를 쓰지 않는다
			.csrf(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.cors(cors -> cors.configurationSource(corsConfigurationSource))

			.authorizeHttpRequests(auth -> auth
				.requestMatchers(SecurityPermitPath.SWAGGER.getPaths()).permitAll()
				.requestMatchers(SecurityPermitPath.HEALTH.getPaths()).permitAll()
				.requestMatchers(SecurityPermitPath.AUTH.getPaths()).permitAll()
				.requestMatchers("/actuator/**").denyAll()   // health 외 actuator는 외부 차단
				// TODO(온보딩 JWT 이슈): JwtAuthenticationFilter 추가 후 anyRequest().authenticated()로 변경
				.anyRequest().permitAll())

			.exceptionHandling(exception -> exception
				.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler));

		return http.build();
	}
}
