package com.finmate.global.apiPayload.exception.code;

import org.springframework.http.HttpStatus;

/**
 * 성공·에러 코드의 공통 인터페이스.
 * 도메인별 코드(예: UserErrorCode)도 이 인터페이스를 구현한다.
 */
public interface BaseCode {

	HttpStatus getHttpStatus();

	String getCode();

	String getMessage();
}
