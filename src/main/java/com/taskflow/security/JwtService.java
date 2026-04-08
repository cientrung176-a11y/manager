package com.taskflow.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service @Slf4j
public class JwtService {
    private final SecretKey key;
    private final long accessExpiry, refreshExpiry;
    public JwtService(
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.access-token-expiry-ms}") long accessExpiry,
        @Value("${app.jwt.refresh-token-expiry-ms}") long refreshExpiry) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiry = accessExpiry; this.refreshExpiry = refreshExpiry; }
    public String generateAccessToken(String sub)  { return build(sub,"access",accessExpiry); }
    public String generateRefreshToken(String sub) { return build(sub,"refresh",refreshExpiry); }
    private String build(String sub, String type, long ms) {
        return Jwts.builder().subject(sub).claim("type",type)
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(Instant.now().plusMillis(ms)))
            .signWith(key).compact(); }
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
    public boolean isValid(String token) {
        try { parse(token); return true; }
        catch (JwtException | IllegalArgumentException e) { log.warn("JWT invalid: {}",e.getMessage()); return false; } }
    public String getSubject(String token) { return parse(token).getSubject(); }
}
