/*
 * Copyright (c) 2020 DreamSecurity Corporation. All rights reserved.
 * DreamSecurity Corporation PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package com.hometek.homecamserver.common.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public interface DefaultException {
	static String toCodeString(String name, String value) {
		return String.format("[%s]%s", name, value);
	}

	Code getCode();

	Throwable getThrowable();

	HttpStatus getStatus();

	default Optional<HttpStatus> getDefaultStatus() {
		if (getCode() instanceof DefaultCode) {
			return Optional.of(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return Optional.empty();
	}

	interface Code {
		String name();

		String getValue();

		default String toCodeString() {
			return DefaultException.toCodeString(name(), getValue());
		}
	}

	@Getter
	@AllArgsConstructor(access = AccessLevel.PRIVATE)
	enum DefaultCode implements Code {
		NONE(""),
		UNKNOWN("알수 없음");

		private final String value;

		@Override
		public String toString() {
			return this == NONE ? value : DefaultException.toCodeString(name(), value);
		}
	}
}
