package mss.kanban.notificationservice.application.port;

/**
 * Outbound port gửi email. Adapter mặc định dùng JavaMailSender (Gmail SMTP).
 * Cố ý <b>không ném exception</b> ra ngoài: lỗi gửi mail không được làm hỏng luồng
 * ghi notification in-app (eventual consistency — có thể retry sau).
 */
public interface EmailPort {

    /**
     * @return {@code true} nếu gửi thành công; {@code false} nếu thiếu địa chỉ hoặc gửi lỗi.
     */
    boolean send(String to, String subject, String body);
}
