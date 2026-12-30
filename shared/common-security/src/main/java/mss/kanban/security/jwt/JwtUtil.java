package mss.kanban.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.security.config.SecurityProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Utility class xử lý JWT:
 * - user-service dùng generateToken() khi login thành công.
 * - api-gateway dùng isValid(), extractUserId(), extractRole() để validate token.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final SecurityProperties properties;

    /**
     * Tạo JWT token sau khi xác thực thành công.
     * @param userId ID của user
     * @param role   Role của user (ADMIN, MEMBER, ...)
     * @return JWT token dưới dạng chuỗi
     */
    public String generateToken(String userId, String role, String name) {
        return Jwts.builder()
                .subject(userId)
                .claim("role", role)
                .claim("name", name)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + properties.getExpiration()))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Kiểm tra token có hợp lệ không (chữ ký + hạn dùng).
     */
    public boolean isValid(String token) {
        try {
            Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Lấy userId từ token.
     */
    public String extractUserId(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Lấy role từ token.
     */
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(properties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
