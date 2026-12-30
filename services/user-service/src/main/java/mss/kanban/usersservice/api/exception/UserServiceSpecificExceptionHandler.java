package mss.kanban.usersservice.api.exception;

import lombok.extern.slf4j.Slf4j;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.usersservice.application.exception.EmailDeliveryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class UserServiceSpecificExceptionHandler {

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ApiResponse<Void>> handleTooManyRequests(TooManyRequestsException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ApiResponse.error(429, ex.getMessage()));
    }

    @ExceptionHandler(TwoFactorRequiredException.class)
    public ResponseEntity<ApiResponse<Void>> handleTwoFactorRequired(TwoFactorRequiredException ex) {
        return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED)
                .body(ApiResponse.error(428, ex.getMessage()));
    }

    /**
     * Không gửi được email (SMTP lỗi, hết quota, sai cấu hình...).
     * Chi tiết SMTP chỉ ghi log; client nhận thông báo chung để không lộ hạ tầng.
     */
    @ExceptionHandler(EmailDeliveryException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmailDelivery(EmailDeliveryException ex) {
        log.error("Email delivery failed: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error(503,
                        "We could not send the email right now. Please try again in a few minutes."));
    }
}
