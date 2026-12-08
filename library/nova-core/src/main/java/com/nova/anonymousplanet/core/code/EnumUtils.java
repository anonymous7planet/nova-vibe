package com.nova.anonymousplanet.core.code;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.core.exception.CommonErrorCode;

import java.util.Arrays;
import java.util.Optional;

/**
 * BaseCode Enum 공통 유틸.
 */
public final class EnumUtils {

    private EnumUtils() {
    }

    public static <E extends Enum<E> & BaseCode> Optional<E> findByCode(Class<E> enumType, String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(enumType.getEnumConstants())
                .filter(e -> e.getCode().equals(code))
                .findFirst();
    }

    public static <E extends Enum<E> & BaseCode> E fromCode(Class<E> enumType, String code) {
        return findByCode(enumType, code)
                .orElseThrow(() -> new BaseException(CommonErrorCode.INVALID_INPUT,
                        "%s에 존재하지 않는 코드입니다: %s".formatted(enumType.getSimpleName(), code)));
    }
}
