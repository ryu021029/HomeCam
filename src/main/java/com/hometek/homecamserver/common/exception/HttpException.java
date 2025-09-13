/*
 * Copyright (c) 2020 DreamSecurity Corporation. All rights reserved.
 * DreamSecurity Corporation PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package com.hometek.homecamserver.common.exception;



import com.hometek.homecamserver.common.utils.ExceptionUtil;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Objects;

@Getter
public class HttpException extends RuntimeException {
	private static final long serialVersionUID = 753590692138149925L;

	private final HttpStatus status;

	public HttpException(String message) {
		this(message, null);
	}

	public HttpException(Throwable cause) {
		this(ExceptionUtil.getNotRootMessage(cause), cause);
	}

	public HttpException(String message, Throwable cause) {
		this(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
	}

	public HttpException(HttpStatus status) {
		this(status, (String) null);
	}

	public HttpException(HttpStatus status, String message) {
		this(status, message, null);
	}

	public HttpException(HttpStatus status, Throwable cause) {
		this(status, ExceptionUtil.getNotRootMessage(cause), cause);
	}

	public HttpException(HttpStatus status, String message, Throwable cause) {
		super(String.format("[%s] %s", status, Objects.toString(message, "")), cause);
		this.status = status;
	}
}
