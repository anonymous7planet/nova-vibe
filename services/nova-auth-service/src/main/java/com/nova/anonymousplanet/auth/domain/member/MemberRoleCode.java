package com.nova.anonymousplanet.auth.domain.member;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.persistence.converter.AbstractCodeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MemberRoleCode implements BaseCode {

    USER("R01", "일반 회원"),
    ADMIN("R02", "관리자");

    private final String code;
    private final String description;

    @Converter(autoApply = true)
    public static class MemberRoleCodeConverter extends AbstractCodeConverter<MemberRoleCode> {
        public MemberRoleCodeConverter() {
            super(MemberRoleCode.class);
        }
    }
}
