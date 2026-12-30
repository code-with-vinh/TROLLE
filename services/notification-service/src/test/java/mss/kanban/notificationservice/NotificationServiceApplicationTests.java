package mss.kanban.notificationservice;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test load toàn bộ Spring context.
 *
 * <p>Disabled mặc định: cần hạ tầng thật (PostgreSQL, RabbitMQ, Config Server, Eureka) nên không chạy
 * được trong unit-test/CI không có infra. Logic nghiệp vụ được phủ bằng unit test (Mockito) + slice test
 * ({@code @WebMvcTest}) — xem {@code docs/TESTING.md}. Bật lại khi chạy integration với Testcontainers.
 */
@Disabled("Requires PostgreSQL + RabbitMQ + Config Server; covered by unit/web slice tests (see docs/TESTING.md)")
@SpringBootTest
class NotificationServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
