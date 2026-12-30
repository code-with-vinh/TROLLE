package mss.kanban.usersservice.application.exception;

/**
 * Ném ra khi không gửi được email xác thực / đặt lại mật khẩu.
 * Nguyên nhân gốc (SMTP, cấu hình mail...) chỉ nằm trong cause để ghi log,
 * không đưa ra ngoài cho client.
 */
public class EmailDeliveryException extends RuntimeException {

    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
