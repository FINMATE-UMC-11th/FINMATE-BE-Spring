package com.finmate.global.enums;

import lombok.Getter;

/**
 * 인증 없이 접근을 허용하는 경로 묶음.
 */
@Getter
public enum SecurityPermitPath {

	SWAGGER("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"),
	HEALTH("/actuator/health"),
	// 온보딩(JWT·OAuth) 이슈에서 실제 경로로 채운다
	AUTH("/api/v1/auth/**", "/oauth2/**", "/login/oauth2/**");

	private final String[] paths;

	SecurityPermitPath(String... paths) {
		this.paths = paths;
	}
}
