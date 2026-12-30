package com.fitforge.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.Base64;

/**
 * @param secret Base64 text of the key that signs tokens, at least 32 bytes once decoded
 * @param ttl    how long a token stays valid
 */
@ConfigurationProperties("fitforge.jwt")
public record JwtProperties(String secret, Duration ttl) {

    public static final String ISSUER = "fitforge";

    private static final int MIN_KEY_BYTES = 32;

    public JwtProperties {
        if (secret == null || Base64.getDecoder().decode(secret).length < MIN_KEY_BYTES) {
            throw new IllegalArgumentException(
                    "fitforge.jwt.secret must be Base64 of at least " + MIN_KEY_BYTES + " bytes");
        }
        if (ttl == null || !ttl.isPositive()) {
            throw new IllegalArgumentException("fitforge.jwt.ttl must be a positive duration");
        }
    }

    SecretKey key() {
        return new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256");
    }

    // A record prints every component by default, which would put the key in a log.
    @Override
    public String toString() {
        return "JwtProperties[ttl=" + ttl + "]";
    }
}
