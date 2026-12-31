package com.finmate.global.apiPayload.exception.exception;

import com.finmate.global.apiPayload.exception.code.BaseCode;

import lombok.Getter;

/**
 * 비즈니스 로직에서 던지는 예외.
 * 사용 예: throw new GeneralException(GeneralErrorCode.NOT_FOUND);
 */
@Getter
public class GeneralException extends RuntimeException {

	private final BaseCode code;

	public GeneralException(BaseCode code) {
		super(code.getMessage());
		this.code = code;
	}
}
