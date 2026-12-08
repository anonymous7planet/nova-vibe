package com.nova.anonymousplanet.core;

import com.nova.anonymousplanet.core.id.UuidGenerators;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UuidGeneratorsTest {

    @Test
    void v7_hasVersion7AndIsTimeOrdered() throws InterruptedException {
        UUID first = UuidGenerators.v7();
        Thread.sleep(2);
        UUID second = UuidGenerators.v7();

        assertThat(first.version()).isEqualTo(7);
        assertThat(first.variant()).isEqualTo(2);
        assertThat(first.toString()).isLessThan(second.toString());
    }
}
