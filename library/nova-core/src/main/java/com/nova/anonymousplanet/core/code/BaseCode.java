package com.nova.anonymousplanet.core.code;

/**
 * DB/외부에 저장되는 코드값을 가진 Enum(XxxCode)이 구현하는 인터페이스.
 */
public interface BaseCode {

    /** DB 및 API에 저장/노출되는 코드값 */
    String getCode();

    /** 사람이 읽는 설명 */
    String getDescription();
}
