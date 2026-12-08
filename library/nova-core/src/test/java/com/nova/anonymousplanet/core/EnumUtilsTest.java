package com.nova.anonymousplanet.core;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.core.code.EnumUtils;
import com.nova.anonymousplanet.core.exception.BaseException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnumUtilsTest {

    enum SampleCode implements BaseCode {
        A("A01", "에이"), B("B01", "비");

        private final String code;
        private final String description;

        SampleCode(String code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    @Test
    void fromCode_returnsMatchingEnum() {
        assertThat(EnumUtils.fromCode(SampleCode.class, "B01")).isEqualTo(SampleCode.B);
    }

    @Test
    void fromCode_unknownCode_throws() {
        assertThatThrownBy(() -> EnumUtils.fromCode(SampleCode.class, "ZZZ"))
                .isInstanceOf(BaseException.class);
    }
}
