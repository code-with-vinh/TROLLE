package mss.kanban.notificationservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "notification")
public class NotificationProperties {

    private User user = new User();

    @Data
    public static class User {
        private String serviceUrl = "http://localhost:8081";
    }
}
