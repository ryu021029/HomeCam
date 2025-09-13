/*
 * Copyright (c) 2020 DreamSecurity Corporation. All rights reserved.
 * DreamSecurity Corporation PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package com.hometek.homecamserver.common.utils;


import com.fasterxml.jackson.core.type.TypeReference;
import com.hometek.homecamserver.common.exception.CommonException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StopWatch;

import java.lang.annotation.Annotation;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommonUtil {
	public static final String SEPARATOR = "\f";
	private static String hostName;
	private static String hostAddress;

	public static synchronized String getHostName() {
		try {
			if (hostName == null) {
				hostName = InetAddress.getLocalHost().getHostName();
			}
			return hostName;
		} catch (UnknownHostException e) {
			throw new CommonException(e);
		}
	}

	public static synchronized String getHostAddress() {
		try {
			if (hostAddress == null) {
				hostAddress = InetAddress.getLocalHost().getHostAddress();
			}
			return hostAddress;
		} catch (UnknownHostException e) {
			throw new CommonException(e);
		}
	}

	///////////////////////////////////////////////////////////////////////////

	public static <T, R> Function<T, R> toFunction(Consumer<T> consumer, R result) {
		return t -> {
			consumer.accept(t);
			return result;
		};
	}

	public static <T, U, R> Function<T, R> toFunction(BiConsumer<T, U> consumer, U params, R result) {
		return t -> {
			consumer.accept(t, params);
			return result;
		};
	}

	public static <T, R> Consumer<T> toConsumer(Function<T, R> function) {
		return function::apply;
	}

	public static <T, R> Supplier<R> toSupplier(Function<T, R> function) {
		return () -> function.apply(null);
	}

	///////////////////////////////////////////////////////////////////////////

	/**
	 * <a href = "http://gafter.blogspot.com/2006/12/super-type-tokens.html">FYI</a>
	 *
	 * @param resultTypeRef e.g. {@code new TypeReference<Map<String, String>>() {}}
	 */
	@SuppressWarnings("unchecked")
	public static <T> Class<T> getClass(TypeReference<T> resultTypeRef) {
		return (Class<T>) ((ParameterizedType) resultTypeRef.getType()).getRawType();
	}

	public static Optional<ParameterizedType> getSuperClassParameterizedType(Class<?> clazz) {
		Type type = clazz.getGenericSuperclass();
		if (type == null) {
			return Optional.empty();
		} else if (type instanceof ParameterizedType) {
			return Optional.of((ParameterizedType) type);
		} else {
			Class<?> superClass = clazz.getSuperclass();
			return getSuperClassParameterizedType(superClass);
		}
	}

	///////////////////////////////////////////////////////////////////////////

	public static <T> T copyFields(T src, T des, Class<? extends Annotation> anno) {
		CommonException.assertTrue(src.getClass() == des.getClass(), CommonException.ErrorCode.INVALID_ARGUMENT,
				String.format("The source type(%s) and the destination type(%s) must be the same",
						src.getClass().getName(), des.getClass().getName()), null);
		FieldUtils.getFieldsListWithAnnotation(src.getClass(), anno)
				.forEach(f -> {
					f.setAccessible(true);
					ReflectionUtils.setField(f, des, ReflectionUtils.getField(f, src));
				});
		return des;
	}

	///////////////////////////////////////////////////////////////////////////

	public static StopWatch initWatch(String id) {
		return new StopWatch(id);
	}

	public static void startWatch(StopWatch sw, String taskName) {
		Optional.ofNullable(sw)
				.ifPresent(a -> a.start((a.getTaskCount() + 1) + ". " + taskName));
	}

	public static void stopWatch(StopWatch sw) {
		Optional.ofNullable(sw)
				.ifPresent(StopWatch::stop);
	}

	public static String printWatch(StopWatch sw) {
		return Optional.ofNullable(sw)
				.map(a -> a.getTotalTimeSeconds() + " sec, " + a.prettyPrint())
				.orElse("");
	}
	public static String maskName(String name) {
		if (name == null || name.length() <= 1) {
			return name; // 이름이 2자 이하인 경우 변경 없이 반환
		}

		char[] nameChars = name.toCharArray();
		for (int i = 0; i < nameChars.length ; i++) {
			if(i==1){
				nameChars[i] = '*'; // 첫 글자와 마지막 글자를 제외하고 '*'로 변경
			}
		}

		return new String(nameChars);
	}
	public static boolean isNumeric(String str) {
		return str != null && str.matches("\\d+");
	}
	public static String String2FormatDateTime (String sDate){

		SimpleDateFormat inputFormat = new SimpleDateFormat("yyyyMMddHHmmss");
		SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy.M.d HH:mm:ss");
	    String formattedDate = sDate;
		try {
			Date date = inputFormat.parse(sDate);
			formattedDate = outputFormat.format(date);
//			System.out.println(formattedDate);  // 출력: 2024.4.29 13:39:47
		} catch (ParseException e) {
//			log.debug("Invalid input string format");
			e.printStackTrace();
		}
		return formattedDate;
	}
	public static String maskPhoneNumber(String phoneNumber) {



		if (phoneNumber == null || phoneNumber.length() < 11) {
			return "010-****-****"; // 전화번호 길이가 11자가 아니면 처리하지 않음
		}

		String firstPart="";
		String middlePart="";
		String lastPart ="";
		// 전화번호의 구성 부분을 추출
		if(phoneNumber.length()  == 11){
			firstPart = phoneNumber.substring(0, 3);  // 처음 세 자리
			middlePart = "****";                      // 마스킹 부분
			lastPart = phoneNumber.substring(7);      // 마지막 네 자리
		}
		else {
			firstPart = phoneNumber.substring(0, 4);  // 처음 세 자리
			middlePart = "****";                      // 마스킹 부분
			lastPart = phoneNumber.substring(8);      // 마지막 네 자리
		}


		// 포매팅된 전화번호 반환
		return firstPart + "-" + middlePart + "-" + lastPart;
	}
	public static String formatPhoneNumber(String phoneNumber) {



		if (phoneNumber == null || phoneNumber.length() < 11) {
			return phoneNumber; // 전화번호 길이가 11자가 아니면 처리하지 않음
		}

		String firstPart="";
		String middlePart="";
		String lastPart ="";
		// 전화번호의 구성 부분을 추출
		if(phoneNumber.length()  == 11){
			firstPart = phoneNumber.substring(0, 3);  // 처음 세 자리
			middlePart = phoneNumber.substring(3, 7);  // 처음 세 자리
			lastPart = phoneNumber.substring(7);      // 마지막 네 자리
		}
		else {
			firstPart = phoneNumber.substring(0, 4);  // 처음 세 자리
			middlePart =phoneNumber.substring(4, 8);  // 처음 세 자리                // 마스킹 부분
			lastPart = phoneNumber.substring(8);      // 마지막 네 자리
		}


		// 포매팅된 전화번호 반환
		return firstPart + "-" + middlePart + "-" + lastPart;
	}
	public static String maskDate(String date) {
		if (date == null || date.length() != 8) {
			return date; // 입력값이 유효하지 않은 경우 변경 없이 반환
		}

		// 날짜의 년, 월, 일을 추출
		String year = date.substring(0, 4);
		String month = date.substring(4, 6);
		// 일자 마스킹 처리
		String maskedDay = "**";

		// 최종 문자열 조합
		return year + "." + month + "." + maskedDay;
	}
	public static String formatDate(String date) {
		if (date == null || date.length() != 8) {
			return date; // 입력값이 유효하지 않은 경우 변경 없이 반환
		}

		// 날짜의 년, 월, 일을 추출
		String year = date.substring(0, 4);
		String month = date.substring(4, 6);
		String day = date.substring(6, 8);

		// 최종 문자열 조합
		return year + "." + month + "." + day;
	}

	public static String decodeBase64(String base64EncodedString) {
		// Base64 디코더를 이용하여 디코딩
		byte[] decodedBytes = Base64.getDecoder().decode(base64EncodedString);
		// 디코딩된 바이트 배열을 문자열로 변환
		return new String(decodedBytes);
	}
}
