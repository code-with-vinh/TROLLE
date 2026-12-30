package mss.kanban.notificationservice;

import mss.kanban.common.config.JpaAuditingConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@Import(JpaAuditingConfig.class)
@EnableFeignClients(basePackages = "mss.kanban.notificationservice.infrastructure.feign")
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

}
