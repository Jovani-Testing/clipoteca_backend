package com.clipoteca.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clipoteca.security.jwt")
public record JwtProperties(
        String secret,
        long expirationSeconds
) {
}
