package mss.kanban.usersservice.infrastructure;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import mss.kanban.usersservice.application.exception.EmailDeliveryException;
import mss.kanban.usersservice.application.port.out.EmailPort;
import mss.kanban.usersservice.config.AuthProperties;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthEmailService implements EmailPort {

    private final JavaMailSender mailSender;
    private final AuthProperties authProperties;

    @Override
    public void sendVerificationEmail(String email, String rawToken) {
        String link = frontendUrl("/verify-email?token=" + encode(rawToken));

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(email);
            helper.setSubject("Verify your Kanban account");
            
            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Verify your Kanban account</title>
                </head>
                <body style="margin: 0; padding: 0; background-color: #f4f6f8; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; -webkit-font-smoothing: antialiased;">
                    <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f4f6f8; padding: 40px 10px;">
                        <tr>
                            <td align="center">
                                <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="max-width: 600px; background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 2px 4px -1px rgba(0,0,0,0.03); overflow: hidden;">
                                    <!-- Header with Gradient/Accent -->
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #6366f1 0%%, #4f46e5 100%%); padding: 40px 40px 30px 40px; text-align: center;">
                                            <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 700; letter-spacing: -0.5px;">Kanban Management</h1>
                                        </td>
                                    </tr>
                                    <!-- Body Content -->
                                    <tr>
                                        <td style="padding: 40px; color: #1f2937;">
                                            <h2 style="margin-top: 0; color: #111827; font-size: 20px; font-weight: 600;">Welcome to Kanban Management Tool!</h2>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563; margin-bottom: 24px;">
                                                Thank you for signing up. Please click the button below to verify your email address and activate your account.
                                            </p>
                                            <!-- Action Button -->
                                            <table border="0" cellpadding="0" cellspacing="0" style="margin: 30px auto;">
                                                <tr>
                                                    <td align="center" style="border-radius: 6px; background-color: #6366f1;">
                                                        <a href="%s" target="_blank" style="display: inline-block; padding: 14px 30px; font-size: 16px; font-weight: 600; color: #ffffff; text-decoration: none; border-radius: 6px; border: 1px solid #6366f1;">
                                                            Verify Email Address
                                                        </a>
                                                    </td>
                                                </tr>
                                            </table>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563; margin-top: 24px; margin-bottom: 8px;">
                                                Or use the verification token below:
                                            </p>
                                            <!-- Token Code Box -->
                                            <div style="background-color: #f3f4f6; border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; text-align: center; margin-bottom: 24px;">
                                                <code style="font-family: 'Courier New', Courier, monospace; font-size: 22px; font-weight: 700; color: #4f46e5; letter-spacing: 2px;">%s</code>
                                            </div>
                                            <p style="font-size: 14px; line-height: 1.5; color: #9ca3af; margin-top: 30px; border-top: 1px solid #f3f4f6; padding-top: 20px;">
                                                If you did not create a Kanban account, you can safely ignore this email.
                                            </p>
                                        </td>
                                    </tr>
                                    <!-- Footer -->
                                    <tr>
                                        <td style="background-color: #fafafa; padding: 24px 40px; text-align: center; font-size: 12px; color: #9ca3af; border-top: 1px solid #f3f4f6;">
                                            &copy; 2026 Kanban Management Tool. All rights reserved.
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(link, rawToken);
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException | MailException e) {
            throw new EmailDeliveryException("Failed to send verification email to " + email, e);
        }
    }

    @Override
    public void sendResetPasswordEmail(String email, String rawToken) {
        String link = frontendUrl("/reset-password?token=" + encode(rawToken));

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(email);
            helper.setSubject("Reset your Kanban password");
            
            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Reset your Kanban password</title>
                </head>
                <body style="margin: 0; padding: 0; background-color: #f4f6f8; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; -webkit-font-smoothing: antialiased;">
                    <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f4f6f8; padding: 40px 10px;">
                        <tr>
                            <td align="center">
                                <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="max-width: 600px; background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 2px 4px -1px rgba(0,0,0,0.03); overflow: hidden;">
                                    <!-- Header with Gradient/Accent -->
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #ef4444 0%%, #dc2626 100%%); padding: 40px 40px 30px 40px; text-align: center;">
                                            <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 700; letter-spacing: -0.5px;">Kanban Management</h1>
                                        </td>
                                    </tr>
                                    <!-- Body Content -->
                                    <tr>
                                        <td style="padding: 40px; color: #1f2937;">
                                            <h2 style="margin-top: 0; color: #111827; font-size: 20px; font-weight: 600;">Reset Your Password</h2>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563; margin-bottom: 24px;">
                                                We received a request to reset your Kanban account password. Please click the button below to choose a new password.
                                            </p>
                                            <!-- Action Button -->
                                            <table border="0" cellpadding="0" cellspacing="0" style="margin: 30px auto;">
                                                <tr>
                                                    <td align="center" style="border-radius: 6px; background-color: #ef4444;">
                                                        <a href="%s" target="_blank" style="display: inline-block; padding: 14px 30px; font-size: 16px; font-weight: 600; color: #ffffff; text-decoration: none; border-radius: 6px; border: 1px solid #ef4444;">
                                                            Reset Password
                                                        </a>
                                                    </td>
                                                </tr>
                                            </table>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563; margin-top: 24px; margin-bottom: 8px;">
                                                Or use the reset token below:
                                            </p>
                                            <!-- Token Code Box -->
                                            <div style="background-color: #f3f4f6; border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; text-align: center; margin-bottom: 24px;">
                                                <code style="font-family: 'Courier New', Courier, monospace; font-size: 22px; font-weight: 700; color: #dc2626; letter-spacing: 2px;">%s</code>
                                            </div>
                                            <p style="font-size: 14px; line-height: 1.5; color: #9ca3af; margin-top: 30px; border-top: 1px solid #f3f4f6; padding-top: 20px;">
                                                If you did not request a password reset, you can safely ignore this email.
                                            </p>
                                        </td>
                                    </tr>
                                    <!-- Footer -->
                                    <tr>
                                        <td style="background-color: #fafafa; padding: 24px 40px; text-align: center; font-size: 12px; color: #9ca3af; border-top: 1px solid #f3f4f6;">
                                            &copy; 2026 Kanban Management Tool. All rights reserved.
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(link, rawToken);
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException | MailException e) {
            throw new EmailDeliveryException("Failed to send reset password email to " + email, e);
        }
    }

    @Override
    public void sendChangeEmailVerificationEmail(String email, String rawToken) {
        String link = frontendUrl("/verify-email?type=change-email&token=" + encode(rawToken));

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Confirm your new Kanban email");

            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Confirm your new Kanban email</title>
                </head>
                <body style="margin: 0; padding: 0; background-color: #f4f6f8; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;">
                    <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f4f6f8; padding: 40px 10px;">
                        <tr>
                            <td align="center">
                                <table border="0" cellpadding="0" cellspacing="0" width="100%%" style="max-width: 600px; background-color: #ffffff; border-radius: 12px; overflow: hidden;">
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #0ea5e9 0%%, #2563eb 100%%); padding: 36px 40px; text-align: center;">
                                            <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 700;">Kanban Management</h1>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 40px; color: #1f2937;">
                                            <h2 style="margin-top: 0; color: #111827; font-size: 20px; font-weight: 600;">Confirm Your New Email</h2>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563;">
                                                Click the button below to confirm this email address for your Kanban account.
                                            </p>
                                            <table border="0" cellpadding="0" cellspacing="0" style="margin: 30px auto;">
                                                <tr>
                                                    <td align="center" style="border-radius: 6px; background-color: #2563eb;">
                                                        <a href="%s" target="_blank" style="display: inline-block; padding: 14px 30px; font-size: 16px; font-weight: 600; color: #ffffff; text-decoration: none; border-radius: 6px;">
                                                            Confirm Email
                                                        </a>
                                                    </td>
                                                </tr>
                                            </table>
                                            <p style="font-size: 16px; line-height: 1.6; color: #4b5563; margin-top: 24px; margin-bottom: 8px;">
                                                Or use the confirmation token below:
                                            </p>
                                            <div style="background-color: #f3f4f6; border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; text-align: center; margin-bottom: 24px;">
                                                <code style="font-family: 'Courier New', Courier, monospace; font-size: 22px; font-weight: 700; color: #2563eb; letter-spacing: 2px;">%s</code>
                                            </div>
                                            <p style="font-size: 14px; line-height: 1.5; color: #9ca3af; margin-top: 30px; border-top: 1px solid #f3f4f6; padding-top: 20px;">
                                                If you did not request this change, you can safely ignore this email.
                                            </p>
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(link, rawToken);

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException | MailException e) {
            throw new EmailDeliveryException("Failed to send change email verification to " + email, e);
        }
    }

    private String encode(String token) {
        return URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String frontendUrl(String path) {
        return authProperties.getFrontendBaseUrl().replaceAll("/+$", "") + path;
    }
}
