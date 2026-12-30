package mss.kanban.common.feign;

import feign.RetryableException;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;

import java.util.Date;

@AutoConfiguration
@ConditionalOnClass(FeignClient.class)
public class FeignAutoConfiguration {

    /**
     * Registers the internal service key header interceptor.
     * Previously declared @Component in mss.kanban.common — moved here so it is
     * correctly registered via Spring Boot auto-configuration instead of relying
     * on component-scan coverage that services do not have.
     */
    @Bean
    public InternalServiceInterceptor internalServiceInterceptor(
            @Value("${app.internal-service-key:kanban-internal-2026}") String internalServiceKey) {
        return new InternalServiceInterceptor(internalServiceKey);
    }

    /**
     * Retry on transient network failures before the circuit breaker counts a failure.
     * 3 total attempts: initial call + 2 retries.
     * Backoff: 100 ms → 200 ms → capped at 1 000 ms.
     */
    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(100, 1_000, 3);
    }

    /**
     * Wraps 503 / 504 responses as RetryableException so the Retryer above handles them.
     * The retry exhausts before the CircuitBreaker sees a single failure, keeping the
     * failure-rate count accurate for genuine outages rather than one-off glitches.
     * All other status codes delegate to Feign's default decoder.
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        ErrorDecoder defaultDecoder = new ErrorDecoder.Default();
        return (methodKey, response) -> {
            if (response.status() == 503 || response.status() == 504) {
                return new RetryableException(
                        response.status(),
                        "Service temporarily unavailable: " + methodKey,
                        response.request().httpMethod(),
                        (Date) null,
                        response.request()
                );
            }
            return defaultDecoder.decode(methodKey, response);
        };
    }
}
