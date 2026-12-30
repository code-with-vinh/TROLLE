package mss.kanban.usersservice.api.controller;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.usersservice.api.dto.ForgotPasswordRequest;
import mss.kanban.usersservice.api.dto.LoginRequest;
import mss.kanban.usersservice.api.dto.LogoutRequest;
import mss.kanban.usersservice.api.dto.RegisterRequest;
import mss.kanban.usersservice.api.dto.RefreshTokenRequest;
import mss.kanban.usersservice.api.dto.ResendVerificationRequest;
import mss.kanban.usersservice.api.dto.ResetPasswordRequest;
import mss.kanban.usersservice.api.dto.AuditLogResponse;
import mss.kanban.usersservice.api.dto.AuthMessageResponse;
import mss.kanban.usersservice.api.dto.AuthTokenResponse;
import mss.kanban.usersservice.api.dto.SessionResponse;
import mss.kanban.usersservice.api.dto.UserMapper;
import mss.kanban.usersservice.api.dto.UserResponse;
import mss.kanban.usersservice.api.dto.GoogleLoginRequest;
import mss.kanban.usersservice.application.command.SocialLoginCommand;
import mss.kanban.usersservice.application.service.GoogleAuthService;
import mss.kanban.usersservice.application.usecase.AuditLogUseCase;
import mss.kanban.usersservice.application.usecase.AuthUseCase;
import mss.kanban.usersservice.infrastructure.AuthRateLimiter;
import org.springframework.data.domain.PageRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and token management APIs")
public class AuthController {

    private final AuthRateLimiter authRateLimiter;
    private final AuthUseCase authUseCase;
    private final AuditLogUseCase auditLogUseCase;
    private final GoogleAuthService googleAuthService;
    private final UserMapper userMapper;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate a user and return access token with refresh token.")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpServletRequest) {
        authRateLimiter.checkLogin(httpServletRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(userMapper.toResponse(authUseCase.login(
                userMapper.toCommand(
                        request,
                        httpServletRequest.getHeader("User-Agent"),
                        httpServletRequest.getRemoteAddr())
        ))));
    }

    @PostMapping("/google-login")
    @Operation(summary = "Google Login", description = "Authenticate using a Google ID token.")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> googleLogin(@Valid @RequestBody GoogleLoginRequest request) {
        var profile = googleAuthService.verifyToken(request.getIdToken());
        var result = authUseCase.socialLogin(new SocialLoginCommand(
                "google", profile.id(), profile.email(), profile.name()
        ));
        return ResponseEntity.ok(ApiResponse.success(userMapper.toResponse(result)));
    }

    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new user account and send verification email.")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created(
                userMapper.toResponse(authUseCase.register(userMapper.toCommand(request)))));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Use a valid refresh token to rotate the refresh token and issue a new access token.")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
        HttpServletRequest httpServletRequest) {
        authRateLimiter.checkRefresh(httpServletRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(authUseCase.refresh(userMapper.toCommand(request)))));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoke a refresh token by setting revokedAt so it can no longer be used.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> logout(@Valid @RequestBody LogoutRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(authUseCase.logout(userMapper.toCommand(request)))));
    }

    @GetMapping("/sessions")
    @Operation(summary = "List active sessions", description = "List the current user's active (non-revoked, non-expired) login sessions.")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> listSessions(
            @RequestHeader("X-User-Id") String userId) {
        List<SessionResponse> sessions = authUseCase.listSessions(userId).stream()
                .map(userMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(sessions));
    }

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Revoke a session", description = "Revoke one of the current user's login sessions by id.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> revokeSession(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String sessionId) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(authUseCase.revokeSession(userId, sessionId))));
    }

    @GetMapping("/audit-log")
    @Operation(summary = "Security audit log", description = "List the current user's recent security/account events.")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> auditLog(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(value = "size", defaultValue = "50") int size) {
        List<AuditLogResponse> logs = auditLogUseCase.getMyAuditLog(userId, PageRequest.of(0, Math.min(size, 200)))
                .getContent().stream()
                .map(userMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    @GetMapping("/verify-email")
    @Operation(summary = "Verify email", description = "Verify a registered account using the email token.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> verifyEmail(@RequestParam("token") String token) {
        return ResponseEntity.ok(ApiResponse.success(new AuthMessageResponse(authUseCase.verifyEmail(token))));
    }

    @GetMapping("/verify-change-email")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> verifyChangeEmail(@RequestParam("token") String token) {
        return ResponseEntity.ok(ApiResponse.success(new AuthMessageResponse(authUseCase.verifyChangeEmail(token))));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", description = "Request a password reset email.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(authUseCase.forgotPassword(userMapper.toCommand(request)))));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", description = "Reset password using a valid reset token.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(authUseCase.resetPassword(userMapper.toCommand(request)))));
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend verification email", description = "Send a new verification email for an unverified account.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(authUseCase.resendVerification(userMapper.toCommand(request)))));
    }
}
