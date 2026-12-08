package com.nova.anonymousplanet.user.domain.user;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.persistence.converter.AbstractCodeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserStatusCode implements BaseCode {

    ACTIVE("U01", "활성"),
    SUSPENDED("U02", "정지"),
    WITHDRAWN("U03", "탈퇴");

    private final String code;
    private final String description;

    @Converter(autoApply = true)
    public static class UserStatusCodeConverter extends AbstractCodeConverter<UserStatusCode> {
        public UserStatusCodeConverter() {
            super(UserStatusCode.class);
        }
    }
}
