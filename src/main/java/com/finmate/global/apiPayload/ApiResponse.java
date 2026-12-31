package com.finmate.global.apiPayload;

import java.time.LocalDateTime;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.finmate.global.apiPayload.exception.code.BaseCode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 공통 응답 객체. ResponseEntity를 상속해 HTTP 상태 코드와 본문을 함께 반환한다.
 * 컨트롤러는 ApiResponse를 그대로 반환하면 된다.
 */
public class ApiResponse<T> extends ResponseEntity<ApiResponse.Body<T>> {

	private ApiResponse(ResponseEntity<Body<T>> responseEntity) {
		super(responseEntity.getBody(), responseEntity.getHeaders(), responseEntity.getStatusCode());
	}

	@Getter
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	@JsonPropertyOrder({"isSuccess", "code", "message", "result", "timestamp"})
	public static class Body<T> {
		@JsonProperty("isSuccess")
		private Boolean isSuccess;
		private String code;
		private String message;
		private T result;
		@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
		private LocalDateTime timestamp;
	}

	public static <T> ApiResponse<T> onSuccess(BaseCode code, T result) {
		return buildResponse(true, code, result, null);
	}

	public static <T> ApiResponse<T> onSuccess(BaseCode code) {
		return onSuccess(code, null);
	}

	public static <T> ApiResponse<T> onSuccess(HttpHeaders headers, BaseCode code, T result) {
		return buildResponse(true, code, result, headers);
	}

	public static <T> ApiResponse<T> onFailure(BaseCode code, T result) {
		return buildResponse(false, code, result, null);
	}

	public static <T> ApiResponse<T> onFailure(BaseCode code) {
		return onFailure(code, null);
	}

	/**
	 * 실패 응답의 Body만 만든다.
	 * ResponseEntityExceptionHandler 오버라이드, Security 필터처럼
	 * ResponseEntity를 직접 만들어야 하는 곳에서 사용한다.
	 */
	public static <T> Body<T> createFailureBody(BaseCode code, T result) {
		return createBody(false, code, result);
	}

	public static <T> Body<T> createFailureBody(BaseCode code) {
		return createFailureBody(code, null);
	}

	private static <T> ApiResponse<T> buildResponse(boolean isSuccess, BaseCode code, T result, HttpHeaders headers) {
		ResponseEntity.BodyBuilder builder = ResponseEntity.status(code.getHttpStatus());
		if (headers != null) {
			builder.headers(headers);
		}
		return new ApiResponse<>(builder.body(createBody(isSuccess, code, result)));
	}

	private static <T> Body<T> createBody(boolean isSuccess, BaseCode code, T result) {
		return Body.<T>builder()
			.isSuccess(isSuccess)
			.code(code.getCode())
			.message(code.getMessage())
			.result(result)
			.timestamp(LocalDateTime.now())
			.build();
	}
}
