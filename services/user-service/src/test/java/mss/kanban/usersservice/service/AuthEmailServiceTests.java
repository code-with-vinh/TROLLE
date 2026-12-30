package mss.kanban.usersservice.service;

import jakarta.mail.internet.MimeMessage;
import mss.kanban.usersservice.application.exception.EmailDeliveryException;
import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.infrastructure.AuthEmailService;
import mss.kanban.usersservice.infrastructure.VerificationTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthEmailServiceTests {

    @Test
    void sendVerificationEmailUsesMailSenderWithTokenLink() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        
        AuthProperties properties = new AuthProperties();
        properties.setAppBaseUrl("http://localhost:8080");
        AuthEmailService service = new AuthEmailService(mailSender, properties);

        service.sendVerificationEmail("test@example.com", "raw-token");

        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendResetPasswordEmailUsesMailSenderWithTokenText() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        
        AuthEmailService service = new AuthEmailService(mailSender, new AuthProperties());

        service.sendResetPasswordEmail("test@example.com", "reset-token");

        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendVerificationEmailWrapsSmtpFailureWithoutLeakingDetails() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        // MailSendException là RuntimeException nên trước đây thoát ra ngoài, kéo theo rollback + 500 kèm stack trace.
        doThrow(new MailSendException("550-5.4.5 Daily user sending limit exceeded"))
                .when(mailSender).send(any(MimeMessage.class));

        AuthEmailService service = new AuthEmailService(mailSender, new AuthProperties());

        assertThatThrownBy(() -> service.sendVerificationEmail("test@example.com", "raw-token"))
                .isInstanceOf(EmailDeliveryException.class)
                .hasMessageContaining("test@example.com")
                .hasMessageNotContaining("550-5.4.5");
    }

    @Test
    void sendResetPasswordEmailWrapsSmtpFailure() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MailSendException("smtp down")).when(mailSender).send(any(MimeMessage.class));

        AuthEmailService service = new AuthEmailService(mailSender, new AuthProperties());

        assertThatThrownBy(() -> service.sendResetPasswordEmail("test@example.com", "reset-token"))
                .isInstanceOf(EmailDeliveryException.class);
    }

    @Test
    void tokenServiceHashesWithoutStoringRawToken() {
        VerificationTokenService tokenService = new VerificationTokenService();

        String rawToken = tokenService.generateRawToken();
        String hash = tokenService.hashToken(rawToken);

        assertThat(rawToken).isNotBlank();
        assertThat(hash).hasSize(64);
        assertThat(hash).doesNotContain(rawToken);
    }
}
