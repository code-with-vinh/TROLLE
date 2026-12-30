package mss.kanban.usersservice.application.usecase;

import mss.kanban.usersservice.application.command.ForgotPasswordCommand;
import mss.kanban.usersservice.application.command.LoginCommand;
import mss.kanban.usersservice.application.command.LogoutCommand;
import mss.kanban.usersservice.application.command.RefreshTokenCommand;
import mss.kanban.usersservice.application.command.RegisterCommand;
import mss.kanban.usersservice.application.command.ResendVerificationCommand;
import mss.kanban.usersservice.application.command.ResetPasswordCommand;
import mss.kanban.usersservice.application.dto.AuthTokenResult;
import mss.kanban.usersservice.application.dto.SessionResult;
import mss.kanban.usersservice.application.dto.UserResult;

import mss.kanban.usersservice.application.command.SocialLoginCommand;

import java.util.List;

public interface AuthUseCase {

    AuthTokenResult socialLogin(SocialLoginCommand command);

    List<SessionResult> listSessions(String userId);

    String revokeSession(String userId, String sessionId);

    AuthTokenResult login(LoginCommand command);

    UserResult register(RegisterCommand command);

    AuthTokenResult refresh(RefreshTokenCommand command);

    String logout(LogoutCommand command);

    String verifyEmail(String token);

    String verifyChangeEmail(String token);

    String forgotPassword(ForgotPasswordCommand command);

    String resetPassword(ResetPasswordCommand command);

    String resendVerification(ResendVerificationCommand command);
}
