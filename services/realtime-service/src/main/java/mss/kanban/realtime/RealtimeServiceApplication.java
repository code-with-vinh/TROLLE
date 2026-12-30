package mss.kanban.realtime;

import mss.kanban.realtime.config.RealtimeProperties;
import mss.kanban.security.config.SecurityProperties;
import mss.kanban.security.jwt.JwtUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration.class
})
@EnableConfigurationProperties({ SecurityProperties.class, RealtimeProperties.class })
@Import(JwtUtil.class)
@EnableFeignClients(basePackages = "mss.kanban.realtime.infrastructure.feign")
public class RealtimeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RealtimeServiceApplication.class, args);
    }
}
