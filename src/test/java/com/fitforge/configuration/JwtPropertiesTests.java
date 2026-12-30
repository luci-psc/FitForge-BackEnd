package com.fitforge.configuration;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtPropertiesTests {

    private static final Duration TTL = Duration.ofHours(5);

    private static String secretOf(int bytes) {
        return Base64.getEncoder().encodeToString(new byte[bytes]);
    }

    @Test
    void acceptsAKeyOfThirtyTwoBytes() {
        assertThat(new JwtProperties(secretOf(32), TTL).key().getEncoded()).hasSize(32);
    }

    @Test
    void refusesAMissingOrShortKey() {
        String shortSecret = secretOf(31);

        assertThatThrownBy(() -> new JwtProperties(null, TTL))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JwtProperties(shortSecret, TTL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    void refusesAMissingOrZeroLifetime() {
        String secret = secretOf(32);

        assertThatThrownBy(() -> new JwtProperties(secret, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JwtProperties(secret, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void neverPrintsTheKey() {
        String secret = secretOf(32);

        assertThat(new JwtProperties(secret, TTL).toString()).doesNotContain(secret);
    }
}
