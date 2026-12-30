package mss.kanban.notificationservice.infrastructure;

import lombok.extern.slf4j.Slf4j;
import mss.kanban.notificationservice.application.port.EmailPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class JavaMailEmailAdapter implements EmailPort {

    private final JavaMailSender mailSender;
    private final String from;

    public JavaMailEmailAdapter(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:no-reply@kanban.local}") String from
    ) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public boolean send(String to, String subject, String body) {
        if (!StringUtils.hasText(to)) {
            log.warn("Skip email: no recipient address (subject='{}')", subject);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Notification email sent to {}", to);
            return true;
        } catch (Exception e) {
            log.warn("Send notification email to {} failed: {}", to, e.getMessage());
            return false;
        }
    }
}
