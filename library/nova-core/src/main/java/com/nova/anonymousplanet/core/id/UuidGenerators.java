package com.nova.anonymousplanet.core.id;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * 외부 노출용 UUID 생성기.
 *
 * <p>UUID v7(RFC 9562): 앞 48비트가 밀리초 타임스탬프라 생성 순서대로 정렬된다.
 * 무작위인 v4보다 DB 인덱스에 순서대로 쌓여 insert 성능이 좋다.</p>
 */
public final class UuidGenerators {

    private static final SecureRandom RANDOM = new SecureRandom();

    private UuidGenerators() {
    }

    public static UUID v7() {
        long timestamp = System.currentTimeMillis() & 0xFFFF_FFFF_FFFFL;
        long randA = RANDOM.nextInt(1 << 12);
        long randB = RANDOM.nextLong() & 0x3FFF_FFFF_FFFF_FFFFL;

        long msb = (timestamp << 16) | (0x7L << 12) | randA;   // 48bit ts | ver(7) | 12bit rand
        long lsb = 0x8000_0000_0000_0000L | randB;            // variant(10) | 62bit rand
        return new UUID(msb, lsb);
    }
}
