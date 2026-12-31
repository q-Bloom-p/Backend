package com.bloom.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

    private static final String CLAIM_TYPE = "type";
    private static final String CLAIM_ROLE = "role";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final JwtProperties properties;
    private final SecretKey signingKey;

    public JwtProvider(JwtProperties properties) {
        this.properties = properties;
        // 32바이트 미만이면 WeakKeyException으로 기동 시점에 실패
        this.signingKey = Keys.hmacShaKeyFor(properties.secretKey().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(Long userId, String role) {
        return create(userId, TYPE_ACCESS, role, properties.accessTokenExpiration());
    }

    public String createRefreshToken(Long userId) {
        return create(userId, TYPE_REFRESH, null, properties.refreshTokenExpiration());
    }

    /** 서명·만료가 유효한 access 토큰일 때만 값을 반환합니다. */
    public Optional<AccessTokenInfo> parseAccessToken(String token) {
        return parse(token, TYPE_ACCESS)
                .map(claims -> new AccessTokenInfo(
                        Long.valueOf(claims.getSubject()), claims.get(CLAIM_ROLE, String.class)));
    }

    /** 서명·만료가 유효한 refresh 토큰일 때만 userId를 반환합니다. */
    public Optional<Long> parseRefreshToken(String token) {
        return parse(token, TYPE_REFRESH).map(claims -> Long.valueOf(claims.getSubject()));
    }

    private String create(Long userId, String type, String role, Duration expiration) {
        Date now = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim(CLAIM_TYPE, type)
                .claim(CLAIM_ROLE, role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration.toMillis()))
                .signWith(signingKey)
                .compact();
    }

    private Optional<Claims> parse(String token, String type) {
        try {
            Claims claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
            return type.equals(claims.get(CLAIM_TYPE, String.class)) ? Optional.of(claims) : Optional.empty();
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public record AccessTokenInfo(Long userId, String role) {
    }
}
