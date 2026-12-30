package mss.kanban.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Bind cấu hình jwt.secret và jwt.expiration từ application.yml.
 * Service sử dụng phải annotate class chính bằng @EnableConfigurationProperties(SecurityProperties.class)
 * hoặc khai báo @Component cùng với @ConfigurationPropertiesScan.
 */
@Data
@ConfigurationProperties(prefix = "jwt")
public class SecurityProperties {
    /** Khóa bí mật (Base64-encoded) dùng để ký JWT */
    private String secret;
    /** Thời gian sống của token tính bằng millisecond */
    private long expiration = 86400000L; // 24h mặc định
}
