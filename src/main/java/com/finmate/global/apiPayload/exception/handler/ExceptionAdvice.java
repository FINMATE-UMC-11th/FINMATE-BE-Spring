package com.finmate.global.apiPayload.exception.handler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.finmate.global.apiPayload.ApiResponse;
import com.finmate.global.apiPayload.exception.code.BaseCode;
import com.finmate.global.apiPayload.exception.code.GeneralErrorCode;
import com.finmate.global.apiPayload.exception.exception.GeneralException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

/**
 * 모든 @RestController 예외를 ApiResponse 형식으로 변환한다.
 * 500 응답에는 내부 오류 메시지를 담지 않는다.
 */
@Slf4j
@RestControllerAdvice
public class ExceptionAdvice extends ResponseEntityExceptionHandler {

	/** 비즈니스 예외 */
	@ExceptionHandler(GeneralException.class)
	public ApiResponse<Void> handleGeneralException(GeneralException e) {
		BaseCode code = e.getCode();
		log.warn("GeneralException: {} - {}", code.getCode(), code.getMessage());
		return ApiResponse.onFailure(code);
	}

	/** @RequestBody 검증 실패: 필드별 메시지를 result에 담는다 */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
		HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		e.getBindingResult().getFieldErrors().forEach(fieldError ->
			errors.merge(
				fieldError.getField(),
				Optional.ofNullable(fieldError.getDefaultMessage()).orElse(""),
				(existing, added) -> existing + ", " + added));

		log.warn("MethodArgumentNotValidException: {}", errors.keySet());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(ApiResponse.createFailureBody(GeneralErrorCode.INVALID_INPUT_VALUE, errors));
	}

	/** 서비스 계층 @Validated 검증 실패 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ApiResponse<Map<String, String>> handleConstraintViolation(ConstraintViolationException e) {
		Map<String, String> errors = new LinkedHashMap<>();
		e.getConstraintViolations().forEach(violation ->
			errors.merge(violation.getPropertyPath().toString(), violation.getMessage(),
				(existing, added) -> existing + ", " + added));

		log.warn("ConstraintViolationException: {}", errors.keySet());
		return ApiResponse.onFailure(GeneralErrorCode.INVALID_INPUT_VALUE, errors);
	}

	/** JSON 파싱 실패 (잘못된 JSON, enum 값 불일치 등) */
	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
		HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		if (e.getMostSpecificCause() instanceof GeneralException ge) {
			BaseCode code = ge.getCode();
			return ResponseEntity.status(code.getHttpStatus()).body(ApiResponse.createFailureBody(code));
		}
		log.warn("HttpMessageNotReadableException: {}", e.getClass().getSimpleName());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(ApiResponse.createFailureBody(GeneralErrorCode.INVALID_INPUT_VALUE));
	}

	/** @PathVariable, @RequestParam 타입 불일치 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ApiResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
		log.warn("MethodArgumentTypeMismatch: param={}", e.getName());
		return ApiResponse.onFailure(GeneralErrorCode.INVALID_TYPE_VALUE);
	}

	/**
	 * @PreAuthorize 등 메서드 보안에서 발생한 권한 부족 예외.
	 * 컨트롤러 메서드 실행 중(AOP) 던져지므로 DispatcherServlet이 먼저 받아 이 Advice로 들어온다.
	 * 여기서 처리하지 않으면 핸들러를 못 찾은 Security 필터의 AccessDeniedHandler까지 가지 못하고
	 * 아래 handleException(Exception.class)에 잡혀 500으로 나간다.
	 */
	@ExceptionHandler(AccessDeniedException.class)
	public ApiResponse<Void> handleAccessDenied(AccessDeniedException e) {
		log.warn("AccessDeniedException: {}", e.getMessage());
		return ApiResponse.onFailure(GeneralErrorCode.FORBIDDEN);
	}

	/**
	 * 위에서 따로 처리하지 않은 Spring MVC 기본 예외(404 없는 경로, 405 메서드 등)를
	 * Spring 기본 형식(ProblemDetail) 대신 ApiResponse 형식으로 통일한다.
	 */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
		HttpStatusCode statusCode, WebRequest request) {
		BaseCode code = switch (statusCode.value()) {
			case 404 -> GeneralErrorCode.NOT_FOUND;
			case 405 -> GeneralErrorCode.METHOD_NOT_ALLOWED;
			default -> statusCode.is4xxClientError()
				? GeneralErrorCode.INVALID_INPUT_VALUE
				: GeneralErrorCode.INTERNAL_SERVER_ERROR;
		};

		if (statusCode.is5xxServerError()) {
			log.error("MVC internal error: {}", statusCode.value(), e);   // 마지막 인자 e → 스택 트레이스 출력
		} else {
			log.warn("{}: {}", e.getClass().getSimpleName(), statusCode.value());
		}

		return ResponseEntity.status(statusCode).headers(headers).body(ApiResponse.createFailureBody(code));
	}

	/** 처리되지 않은 모든 예외: 원인은 로그에만, 응답에는 공통 메시지만 */
	@ExceptionHandler(Exception.class)
	public ApiResponse<Void> handleException(Exception e) {
		log.error("Unhandled exception", e);
		return ApiResponse.onFailure(GeneralErrorCode.INTERNAL_SERVER_ERROR);
	}
}
