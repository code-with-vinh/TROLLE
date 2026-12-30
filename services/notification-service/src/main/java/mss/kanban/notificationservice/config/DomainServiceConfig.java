package mss.kanban.notificationservice.config;

import mss.kanban.notificationservice.domain.aggregate.NotificationFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServiceConfig {

    @Bean
    public NotificationFactory notificationFactory() {
        return new NotificationFactory();
    }
}
