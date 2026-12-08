package com.nova.anonymousplanet.auth.domain.member;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.persistence.converter.AbstractCodeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MemberStatusCode implements BaseCode {

    ACTIVE("M01", "활성"),
    LOCKED("M02", "잠김"),
    WITHDRAWN("M03", "탈퇴");

    private final String code;
    private final String description;

    @Converter(autoApply = true)
    public static class MemberStatusCodeConverter extends AbstractCodeConverter<MemberStatusCode> {
        public MemberStatusCodeConverter() {
            super(MemberStatusCode.class);
        }
    }
}
