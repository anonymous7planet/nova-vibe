package com.nova.anonymousplanet.persistence.converter;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.core.code.EnumUtils;
import jakarta.persistence.AttributeConverter;

/**
 * BaseCode Enum을 code 값으로 저장하는 컨버터의 베이스.
 * 각 XxxCode Enum 내부에 static class XxxCodeConverter로 상속해 사용한다.
 *
 * <pre>{@code
 * @jakarta.persistence.Converter(autoApply = true)
 * public static class UserStatusCodeConverter extends AbstractCodeConverter<UserStatusCode> {
 *     public UserStatusCodeConverter() { super(UserStatusCode.class); }
 * }
 * }</pre>
 */
public abstract class AbstractCodeConverter<E extends Enum<E> & BaseCode> implements AttributeConverter<E, String> {

    private final Class<E> enumType;

    protected AbstractCodeConverter(Class<E> enumType) {
        this.enumType = enumType;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        return dbData == null ? null : EnumUtils.fromCode(enumType, dbData);
    }
}
