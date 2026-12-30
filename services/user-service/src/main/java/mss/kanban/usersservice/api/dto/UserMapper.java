package mss.kanban.usersservice.api.dto;

import mss.kanban.usersservice.application.command.BatchUsersQuery;
import mss.kanban.usersservice.application.command.ChangeEmailCommand;
import mss.kanban.usersservice.application.command.ChangePasswordCommand;
import mss.kanban.usersservice.application.command.ForgotPasswordCommand;
import mss.kanban.usersservice.application.command.LoginCommand;
import mss.kanban.usersservice.application.command.LogoutCommand;
import mss.kanban.usersservice.application.command.RefreshTokenCommand;
import mss.kanban.usersservice.application.command.RegisterCommand;
import mss.kanban.usersservice.application.command.ResendVerificationCommand;
import mss.kanban.usersservice.application.command.ResetPasswordCommand;
import mss.kanban.usersservice.application.command.UpdateProfileCommand;
import mss.kanban.usersservice.application.dto.AuditLogResult;
import mss.kanban.usersservice.application.dto.AuthTokenResult;
import mss.kanban.usersservice.application.dto.PublicUserResult;
import mss.kanban.usersservice.application.dto.SessionResult;
import mss.kanban.usersservice.application.dto.UserProfileResult;
import mss.kanban.usersservice.application.dto.UserResult;
import mss.kanban.usersservice.domain.repository.UserSearchView;
import org.springframework.stereotype.Component;

/**
 * Mapper between API-layer DTOs and Application-layer commands/results.
 */
@Component
public class UserMapper {

    // ── Request → Command ──

    public LoginCommand toCommand(LoginRequest request, String deviceInfo, String ipAddress) {
        return new LoginCommand(request.email(), request.password(), request.twoFactorCode(), deviceInfo, ipAddress);
    }

    public RegisterCommand toCommand(RegisterRequest request) {
        return new RegisterCommand(request.email(), request.password(), request.displayName());
    }

    public RefreshTokenCommand toCommand(RefreshTokenRequest request) {
        return new RefreshTokenCommand(request.refreshToken());
    }

    public LogoutCommand toCommand(LogoutRequest request) {
        return new LogoutCommand(request.refreshToken());
    }

    public ForgotPasswordCommand toCommand(ForgotPasswordRequest request) {
        return new ForgotPasswordCommand(request.email());
    }

    public ResetPasswordCommand toCommand(ResetPasswordRequest request) {
        return new ResetPasswordCommand(request.token(), request.newPassword());
    }

    public ResendVerificationCommand toCommand(ResendVerificationRequest request) {
        return new ResendVerificationCommand(request.email());
    }

    public ChangeEmailCommand toCommand(ChangeEmailRequest request) {
        return new ChangeEmailCommand(request.newEmail());
    }

    public ChangePasswordCommand toCommand(ChangePasswordRequest request) {
        return new ChangePasswordCommand(request.oldPassword(), request.newPassword());
    }

    public UpdateProfileCommand toCommand(UpdateUserProfileRequest request) {
        return new UpdateProfileCommand(
                request.displayName(),
                request.fullName(),
                request.bio(),
                request.jobTitle(),
                request.phoneNumber(),
                request.timezone(),
                request.locale()
        );
    }

    public BatchUsersQuery toQuery(BatchUsersRequest request) {
        return new BatchUsersQuery(request.userIds());
    }

    // ── Result → Response ──

    public AuthTokenResponse toResponse(AuthTokenResult result) {
        return new AuthTokenResponse(
                result.tokenType(),
                result.accessToken(),
                result.accessTokenExpiresAt(),
                result.refreshToken(),
                result.refreshTokenExpiresAt()
        );
    }

    public AuditLogResponse toResponse(AuditLogResult result) {
        return new AuditLogResponse(
                result.id(),
                result.action(),
                result.detail(),
                result.ipAddress(),
                result.createdAt()
        );
    }

    public SessionResponse toResponse(SessionResult result) {
        return new SessionResponse(
                result.id(),
                result.deviceInfo(),
                result.ipAddress(),
                result.createdAt(),
                result.expiresAt()
        );
    }

    public UserResponse toResponse(UserResult result) {
        return new UserResponse(
                result.id(),
                result.email(),
                result.role(),
                result.active(),
                result.emailVerified(),
                result.lastLoginAt(),
                result.deletedAt(),
                result.createdAt(),
                result.updatedAt(),
                toProfileResponse(result.profile())
        );
    }

    public UserProfileResponse toProfileResponse(UserProfileResult profile) {
        if (profile == null) {
            return null;
        }
        return new UserProfileResponse(
                profile.userId(),
                profile.displayName(),
                profile.fullName(),
                profile.avatarUrl(),
                profile.bio(),
                profile.jobTitle(),
                profile.phoneNumber(),
                profile.timezone(),
                profile.locale(),
                profile.onboardedAt(),
                profile.updatedAt()
        );
    }

    public PublicUserResponse toResponse(PublicUserResult result) {
        return new PublicUserResponse(
                result.id(),
                result.email(),
                result.displayName(),
                result.fullName(),
                result.avatarUrl(),
                result.bio(),
                result.jobTitle()
        );
    }

    public InternalUserResponse toInternalResponse(PublicUserResult result) {
        return new InternalUserResponse(
                result.id(),
                result.email(),
                result.displayName(),
                result.fullName(),
                result.avatarUrl(),
                result.bio(),
                result.jobTitle()
        );
    }

    public UserSearchResponse toResponse(UserSearchView view) {
        return new UserSearchResponse(
                view.id(),
                view.email(),
                view.displayName(),
                view.fullName(),
                view.avatarUrl()
        );
    }
}
