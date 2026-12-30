package mss.kanban.notificationservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Pool riêng cho việc gửi email.
 *
 * <p>SMTP mất vài giây mỗi thư, nên không được chạy trên thread của listener AMQP:
 * nếu chạy chung, một queue sẽ bị chặn và message ùn lại. Pool được giới hạn để
 * không tạo thread vô hạn.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    public static final String EMAIL_EXECUTOR = "notificationEmailExecutor";

    @Bean(EMAIL_EXECUTOR)
    public Executor notificationEmailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("notif-email-");
        // Hàng đợi đầy thì trả việc về cho caller (backpressure) thay vì vứt email đi.
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
