package mss.kanban.usersservice.service;

import mss.kanban.usersservice.application.command.ForgotPasswordCommand;
import mss.kanban.usersservice.application.command.LoginCommand;
import mss.kanban.usersservice.application.command.LogoutCommand;
import mss.kanban.usersservice.application.command.RefreshTokenCommand;
import mss.kanban.usersservice.application.command.RegisterCommand;
import mss.kanban.usersservice.application.command.ResendVerificationCommand;
import mss.kanban.usersservice.application.command.ResetPasswordCommand;
import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.domain.entity.EmailVerification;
import mss.kanban.usersservice.domain.entity.RefreshToken;
import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.UserProfile;
import mss.kanban.usersservice.application.port.out.EmailPort;
import mss.kanban.usersservice.domain.repository.EmailVerificationRepository;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import mss.kanban.usersservice.domain.repository.UserProfileRepository;
import mss.kanban.usersservice.domain.repository.UserRepository;
import mss.kanban.usersservice.domain.repository.OAuthProviderRepository;
import mss.kanban.usersservice.application.usecase.AuditLogUseCase;
import mss.kanban.usersservice.application.usecase.AuthUseCaseService;
import mss.kanban.usersservice.application.usecase.TwoFactorUseCase;
import mss.kanban.usersservice.api.exception.TwoFactorRequiredException;
import mss.kanban.usersservice.infrastructure.VerificationTokenService;
import mss.kanban.security.config.SecurityProperties;
import mss.kanban.security.jwt.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseServiceTests {

    private static final String USER_ID = "user-1";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private EmailVerificationRepository emailVerificationRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private EmailPort emailService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuditLogUseCase auditLog;

    @Mock
    private TwoFactorUseCase twoFactorUseCase;

    @Mock
    private OAuthProviderRepository oauthProviderRepository;

    private AuthUseCaseService authService;
    private VerificationTokenService tokenService;
    private PasswordEncoder passwordEncoder;
    private SecurityProperties securityProperties;

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties();
        tokenService = new VerificationTokenService();
        passwordEncoder = new BCryptPasswordEncoder();
        securityProperties = new SecurityProperties();
        authService = new AuthUseCaseService(
                userRepository,
                userProfileRepository,
                oauthProviderRepository,
                emailVerificationRepository,
                refreshTokenRepository,
                passwordEncoder,
                tokenService,
                emailService,
                properties,
                jwtUtil,
                securityProperties,
                auditLog,
                twoFactorUseCase
        );
    }

    @Test
    void loginReturnsAccessAndRefreshTokens() {
        User user = activeUser(true);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken(USER_ID, "MEMBER", "Test User")).thenReturn("access-token");

        var response = authService.login(new LoginCommand(" Test@Example.com ", "password123", null, "Chrome", "127.0.0.1"));

        verify(refreshTokenRepository).save(any(RefreshToken.class));
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(user.getLastLoginAt()).isNotNull();
    }

    @Test
    void loginRejectsUnverifiedUser() {
        User user = activeUser(false);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(
                new LoginCommand("test@example.com", "password123", null, "Chrome", "127.0.0.1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email or password is invalid.");
    }

    @Test
    void loginRequiresTwoFactorCodeWhenEnabledAndCodeMissing() {
        User user = activeUser(true);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(twoFactorUseCase.isEnabled(USER_ID)).thenReturn(true);

        assertThatThrownBy(() -> authService.login(
                new LoginCommand("test@example.com", "password123", null, "Chrome", "127.0.0.1")))
                .isInstanceOf(TwoFactorRequiredException.class);

        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void loginRejectsInvalidTwoFactorCode() {
        User user = activeUser(true);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(twoFactorUseCase.isEnabled(USER_ID)).thenReturn(true);
        when(twoFactorUseCase.verifyForLogin(USER_ID, "000000")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(
                new LoginCommand("test@example.com", "password123", "000000", "Chrome", "127.0.0.1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid two-factor authentication code.");
    }

    @Test
    void loginSucceedsWithValidTwoFactorCode() {
        User user = activeUser(true);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(twoFactorUseCase.isEnabled(USER_ID)).thenReturn(true);
        when(twoFactorUseCase.verifyForLogin(USER_ID, "123456")).thenReturn(true);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken(USER_ID, "MEMBER", "Test User")).thenReturn("access-token");

        var response = authService.login(
                new LoginCommand("test@example.com", "password123", "123456", "Chrome", "127.0.0.1"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void refreshRotatesRefreshTokenForActiveRefreshToken() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(USER_ID);
        refreshToken.setTokenHash(tokenService.hashToken("refresh-token"));
        refreshToken.setDeviceInfo("Chrome");
        refreshToken.setExpiresAt(OffsetDateTime.now().plusDays(1));
        refreshToken.setIpAddress(java.net.InetAddress.getLoopbackAddress());

        when(refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(tokenService.hashToken("refresh-token")))
                .thenReturn(Optional.of(refreshToken));
        when(userRepository.findByIdAndDeletedAtIsNull(USER_ID)).thenReturn(Optional.of(activeUser(true)));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken(USER_ID, "MEMBER", "Test User")).thenReturn("new-access-token");

        var response = authService.refresh(new RefreshTokenCommand("refresh-token"));

        assertThat(response.accessToken()).isEqualTo("new-access-token");
        assertThat(response.refreshToken()).isNotEqualTo("refresh-token");
        assertThat(refreshToken.getRevokedAt()).isNotNull();
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void refreshRejectsReusedTokenAndRevokesOtherActiveTokens() {
        RefreshToken revokedToken = new RefreshToken();
        revokedToken.setUserId(USER_ID);
        revokedToken.setTokenHash(tokenService.hashToken("reused-token"));
        revokedToken.setRevokedAt(OffsetDateTime.now().minusMinutes(1));
        revokedToken.setExpiresAt(OffsetDateTime.now().plusDays(1));

        RefreshToken activeToken = new RefreshToken();
        activeToken.setUserId(USER_ID);
        activeToken.setTokenHash(tokenService.hashToken("active-token"));
        activeToken.setExpiresAt(OffsetDateTime.now().plusDays(1));

        when(refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(tokenService.hashToken("reused-token")))
                .thenReturn(Optional.empty());
        when(refreshTokenRepository.findByTokenHash(tokenService.hashToken("reused-token")))
                .thenReturn(Optional.of(revokedToken));
        when(refreshTokenRepository.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(eq(USER_ID), any(OffsetDateTime.class)))
                .thenReturn(List.of(activeToken));

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenCommand("reused-token")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Refresh token is invalid or revoked.");

        assertThat(activeToken.getRevokedAt()).isNotNull();
    }

    @Test
    void logoutRevokesRefreshToken() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(USER_ID);
        refreshToken.setTokenHash(tokenService.hashToken("logout-token"));
        refreshToken.setExpiresAt(OffsetDateTime.now().plusDays(1));

        when(refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(tokenService.hashToken("logout-token")))
                .thenReturn(Optional.of(refreshToken));

        String message = authService.logout(new LogoutCommand("logout-token"));

        assertThat(message).isEqualTo("Logged out successfully.");
        assertThat(refreshToken.getRevokedAt()).isNotNull();
    }

    @Test
    void registerCreatesUserProfileRegisterTokenAndSendsEmail() {
        when(userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", USER_ID);
            return user;
        });
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(emailVerificationRepository.save(any(EmailVerification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = authService.register(new RegisterCommand(" Test@Example.com ", "password123", null));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<UserProfile> profileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        ArgumentCaptor<EmailVerification> verificationCaptor = ArgumentCaptor.forClass(EmailVerification.class);
        verify(userRepository).save(userCaptor.capture());
        verify(userProfileRepository).save(profileCaptor.capture());
        verify(emailVerificationRepository).save(verificationCaptor.capture());
        verify(emailService).sendVerificationEmail(eq("test@example.com"), any(String.class));
        verify(userRepository, atLeastOnce()).existsByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com");

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(passwordEncoder.matches("password123", savedUser.getPasswordHash())).isTrue();
        assertThat(savedUser.getRole()).isEqualTo("MEMBER");
        assertThat(savedUser.isActive()).isTrue();
        assertThat(savedUser.isEmailVerified()).isFalse();
        assertThat(profileCaptor.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(profileCaptor.getValue().getDisplayName()).isEqualTo("test");
        assertThat(verificationCaptor.getValue().getType()).isEqualTo("REGISTER");
        assertThat(verificationCaptor.getValue().getTokenHash()).hasSize(64);
        assertThat(response.email()).isEqualTo("test@example.com");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterCommand("test@example.com", "password123", "Test")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email is already registered.");

        verify(userRepository, never()).save(any());
    }

    @Test
    void verifyEmailMarksUserVerifiedAndTokenUsed() {
        String rawToken = "verify-token";
        EmailVerification verification = verification(USER_ID, "REGISTER", rawToken,
                OffsetDateTime.now().plusHours(1));
        User user = activeUser(false);
        when(emailVerificationRepository.findByTokenHashAndTypeAndUsedAtIsNull(
                tokenService.hashToken(rawToken), "REGISTER"))
                .thenReturn(Optional.of(verification));
        when(userRepository.findByIdAndDeletedAtIsNull(USER_ID)).thenReturn(Optional.of(user));

        String message = authService.verifyEmail(rawToken);

        assertThat(message).isEqualTo("Email verified successfully.");
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(verification.getUsedAt()).isNotNull();
    }

    @Test
    void verifyEmailRejectsExpiredToken() {
        String rawToken = "expired-token";
        EmailVerification verification = verification(USER_ID, "REGISTER", rawToken,
                OffsetDateTime.now().minusMinutes(1));
        when(emailVerificationRepository.findByTokenHashAndTypeAndUsedAtIsNull(
                tokenService.hashToken(rawToken), "REGISTER"))
                .thenReturn(Optional.of(verification));

        assertThatThrownBy(() -> authService.verifyEmail(rawToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Token has expired.");
    }

    @Test
    void forgotPasswordCreatesResetTokenAndSendsEmailForExistingUser() {
        User user = activeUser(true);
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(emailVerificationRepository.findAllByUserIdAndTypeAndUsedAtIsNull(USER_ID, "RESET_PASSWORD"))
                .thenReturn(List.of());
        when(emailVerificationRepository.save(any(EmailVerification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String message = authService.forgotPassword(new ForgotPasswordCommand(" Test@Example.com "));

        ArgumentCaptor<EmailVerification> captor = ArgumentCaptor.forClass(EmailVerification.class);
        verify(emailVerificationRepository).save(captor.capture());
        verify(emailService).sendResetPasswordEmail(eq("test@example.com"), any(String.class));
        assertThat(captor.getValue().getType()).isEqualTo("RESET_PASSWORD");
        assertThat(message).isEqualTo("If the email exists, a password reset link has been sent.");
    }

    @Test
    void forgotPasswordReturnsSafeSuccessForUnknownEmail() {
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("missing@example.com"))
                .thenReturn(Optional.empty());

        String message = authService.forgotPassword(new ForgotPasswordCommand("missing@example.com"));

        assertThat(message).isEqualTo("If the email exists, a password reset link has been sent.");
        verify(emailVerificationRepository, never()).save(any());
        verify(emailService, never()).sendResetPasswordEmail(any(), any());
    }

    @Test
    void resetPasswordUpdatesHashAndConsumesToken() {
        String rawToken = "reset-token";
        EmailVerification verification = verification(USER_ID, "RESET_PASSWORD", rawToken,
                OffsetDateTime.now().plusMinutes(10));
        User user = activeUser(true);
        user.setPasswordHash(passwordEncoder.encode("old-password"));
        RefreshToken activeToken = new RefreshToken();
        activeToken.setUserId(USER_ID);
        activeToken.setTokenHash(tokenService.hashToken("active-token"));
        activeToken.setExpiresAt(OffsetDateTime.now().plusDays(1));
        when(emailVerificationRepository.findByTokenHashAndTypeAndUsedAtIsNull(
                tokenService.hashToken(rawToken), "RESET_PASSWORD"))
                .thenReturn(Optional.of(verification));
        when(userRepository.findByIdAndDeletedAtIsNull(USER_ID)).thenReturn(Optional.of(user));
        when(refreshTokenRepository.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(eq(USER_ID), any(OffsetDateTime.class)))
                .thenReturn(List.of(activeToken));

        String message = authService.resetPassword(new ResetPasswordCommand(rawToken, "new-password"));

        assertThat(message).isEqualTo("Password reset successfully.");
        assertThat(passwordEncoder.matches("new-password", user.getPasswordHash())).isTrue();
        assertThat(verification.getUsedAt()).isNotNull();
        assertThat(activeToken.getRevokedAt()).isNotNull();
        verify(userRepository).save(user);
        verify(emailVerificationRepository).save(verification);
        verify(refreshTokenRepository).save(activeToken);
    }

    @Test
    void resendVerificationCreatesFreshTokenAndConsumesOldRegisterTokens() {
        User user = activeUser(false);
        EmailVerification oldVerification = verification(USER_ID, "REGISTER", "old-token",
                OffsetDateTime.now().plusHours(1));
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));
        when(emailVerificationRepository.findAllByUserIdAndTypeAndUsedAtIsNull(USER_ID, "REGISTER"))
                .thenReturn(List.of(oldVerification));
        when(emailVerificationRepository.save(any(EmailVerification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.resendVerification(new ResendVerificationCommand("test@example.com"));

        ArgumentCaptor<EmailVerification> captor = ArgumentCaptor.forClass(EmailVerification.class);
        verify(emailVerificationRepository, times(2)).save(captor.capture());
        verify(emailService).sendVerificationEmail(eq("test@example.com"), any(String.class));
        assertThat(oldVerification.getUsedAt()).isNotNull();
        assertThat(captor.getValue().getType()).isEqualTo("REGISTER");
    }

    @Test
    void resendVerificationDoesNotCreateTokenForVerifiedUser() {
        User user = activeUser(true);
        when(userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("test@example.com"))
                .thenReturn(Optional.of(user));

        authService.resendVerification(new ResendVerificationCommand("test@example.com"));

        verify(emailVerificationRepository, never()).save(any());
        verify(emailService, never()).sendVerificationEmail(any(), any());
    }

    private User activeUser(boolean emailVerified) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setEmail("test@example.com");
        user.setActive(true);
        user.setEmailVerified(emailVerified);
        user.setRole("MEMBER");
        return user;
    }

    private EmailVerification verification(String userId, String type, String rawToken, OffsetDateTime expiresAt) {
        EmailVerification verification = new EmailVerification();
        verification.setUserId(userId);
        verification.setType(type);
        verification.setTokenHash(tokenService.hashToken(rawToken));
        verification.setExpiresAt(expiresAt);
        return verification;
    }
}
