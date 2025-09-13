/*
 * Copyright (c) 2020 DreamSecurity Corporation. All rights reserved.
 * DreamSecurity Corporation PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package com.hometek.homecamserver.common.exception;


import com.hometek.homecamserver.common.utils.ExceptionUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CommonException extends RuntimeException
		implements DefaultException {
	private final transient DefaultException.Code code;

	public static void assertTrue(boolean condition, String message) {
		if (!condition) {
			throw new CommonException(message);
		}
	}

	public static void assertTrue(boolean condition, DefaultException.Code code, String message, Throwable cause) {
		if (!condition) {
			throw new CommonException(code, message, cause);
		}
	}

	public CommonException(String message) {
		this(message, null);
	}

	public CommonException(Throwable cause) {
		this(ExceptionUtil.getNotRootMessage(cause), cause);
	}

	public CommonException(String message, Throwable cause) {
		this(DefaultCode.NONE, message, cause);
	}

	public CommonException(DefaultException.Code code) {
		this(code, (String) null);
	}

	public CommonException(DefaultException.Code code, String message) {
		this(code, message, null);
	}

	public CommonException(DefaultException.Code code, Throwable cause) {
		this(code, ExceptionUtil.getNotRootMessage(cause), cause);
	}

	public CommonException(DefaultException.Code code, String message, Throwable cause) {
		super(ExceptionUtil.getMessage(String.valueOf(code), message), cause);
		this.code = code;
	}

	@Override
	public Throwable getThrowable() {
		return this;
	}

	@Override
	public HttpStatus getStatus() {
		return getDefaultStatus().orElseGet(() -> {
			switch ((ErrorCode) getCode()) {
				case EMPTY_INPUT_DATA:
				case INVALID_ARGUMENT:
				case ALREADY_EXISTS:
				case INVALID_PASSWORD:
				case INVALID_NEW_PASSWORD:
					return HttpStatus.BAD_REQUEST;
				case NOT_FOUND:
					return HttpStatus.NOT_FOUND;
				default:
					return HttpStatus.INTERNAL_SERVER_ERROR;
			}
		});
	}

	@Getter
	@AllArgsConstructor(access = AccessLevel.PRIVATE)
	public enum ErrorCode implements DefaultException.Code {
		// 400
		EMPTY_INPUT_DATA("데이타가 비어 있습니다."),
		INVALID_ARGUMENT("요청 값이 잘못 되었습니다."),
		ALREADY_EXISTS("이미 해당 값이 존재합니다."),

		// 401
		UNAUTHORIZED("인증되지 않았습니다."),
		NO_VALID_TOKEN("유효한 토큰이 없습니다."),
		FAILED_CREDENTIALS("아이디 또는 비밀번호가 틀립니다."),
		INVALID_SIGNATURE("잘못된 서명입니다."),
		EXPIRED_TOKEN("만료된 토큰입니다."),
		NOT_SUPPORTED_TOKEN("지원되지 않는 토큰입니다."),
		INVALID_TOKEN("토큰이 잘못되었습니다."),

		// 40X
		FORBIDDEN("접근 권한이 없습니다."), // 403
		NOT_FOUND("데이타를 찾을수 없습니다."), // 404

		// 500
		ID_IS_NULL("아이디가 비어 있습니다."),
		NO_ID_FIELD("아이디 필드가 없습니다."),
		NOT_LOGGED_IN("로그인하지 않았습니다."),
		NOT_SUPPORTED("아직 지원하지 않습니다."),
		NOT_ACTIVATED("사용중이지 않습니다."),

		INVALID_PASSWORD("아이디 또는 비밀번호가 일치하지 않습니다."),
		INVALID_NEW_PASSWORD("새 비밀번호와 확인 비밀번호가 일치하지 않습니다."),
		EXCEED_LOGIN_FAIL_COUNT("로그인 실패 횟수를 초과했습니다."),

		DB_ERROR("DB 사용중 에러가 발생했습니다."),
		CHALLENGE_ERROR("Challenge 값 오류"),
		IMAGING_ERROR("이미지 처리중 에러가 발생했습니다."),
		FILES_ERROR("파일 처리중 에러가 발생했습니다."),
		FILES_IS_NOR_EXIST("파일이 존재하지 않습니다."),
		ENCRYPTION_ERROR("암/복호화중 에러가 발생했습니다."),
		EMAIL_ERROR("이메일 발송중 에러가 발생했습니다."),
		HTTP_CLIENT_ERROR("레거시 요청중 에러가 발생했습니다.");

		private final String value;

		@Override
		public String toString() {
			return toCodeString();
		}
	}
}
