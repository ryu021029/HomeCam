/*
 * Copyright (c) 2020 DreamSecurity Corporation. All rights reserved.
 * DreamSecurity Corporation PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package com.hometek.homecamserver.common.utils;


import com.hometek.homecamserver.common.exception.DefaultException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.Objects;
import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExceptionUtil {
	public static final String CAUSED_BY = " Caused by: ";

	public static Throwable getRootCause(Throwable e) {
		return Optional.ofNullable(ExceptionUtils.getRootCause(e))
				.orElse(e);
	}

	public static String getRootMessage(Throwable e) {
		return getRootCause(e).getMessage();
	}

	public static String getNotRootMessage(Throwable e) {
		return e == getRootCause(e) ? "" : e.getMessage();
	}

	public static String getMessage(Throwable e) {
		Throwable cause = getRootCause(e);
		return e == cause ? e.getMessage() : getMessage(e.getMessage(), cause.getMessage());
	}

	public static String getMessage(String msg, String causeMsg) {
		return getMessage(CAUSED_BY, msg, causeMsg);
	}

	public static String getMessage(String delimiter, String msg, String causeMsg) {
		return Objects.toString(msg, "") + (StringUtils.isEmpty(causeMsg) ? "" : delimiter + causeMsg);
	}

	public static String getMessageAndType(Throwable e) {
		Throwable cause = getRootCause(e);
		return e == cause ? ExceptionUtils.getMessage(e)
				: getMessage(ExceptionUtils.getMessage(e), ExceptionUtils.getMessage(cause));
	}

	public static String getMessageWithoutArgs(Throwable e) {
		String message = getMessage(e);
		return getMessageWithoutArgs(message);
	}

	public static String getMessageWithoutArgs(String message) {
		if (message == null)
			return "";
		String before = StringUtils.substringBefore(message, CommonUtil.SEPARATOR);
		String after = StringUtils.substringAfterLast(message, CAUSED_BY);
		return before + (StringUtils.isEmpty(after) ? "" : CAUSED_BY + after);
	}

	public static String getRootCausedByMessage(Throwable e) {
		return Objects.toString(getRootCause(e).getMessage(), "");
	}

	public static <T extends DefaultException> DefaultException.Code getErrorCode(Throwable e, Class<T> clazz) {
		return Optional.ofNullable(getErrorOrNull(e, clazz))
				.map(DefaultException::getCode)
				.orElse(DefaultException.DefaultCode.UNKNOWN);
	}

	public static <T extends DefaultException> DefaultException getErrorOrNull(Throwable e, Class<T> clazz) {
		return (DefaultException) ExceptionUtils.getThrowableList(e).stream()
				.filter(clazz::isInstance)
				.findFirst()
				.orElse(null);
	}

	public static String getMessage(DefaultException.Code code, String message) {
		return ExceptionUtil.getMessage(
				StringUtils.isEmpty(code.getValue()) ? "" : " ", code.getValue(), message);
	}
}
