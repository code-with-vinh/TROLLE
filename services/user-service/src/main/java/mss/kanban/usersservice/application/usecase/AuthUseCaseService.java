package mss.kanban.usersservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.usersservice.api.exception.TwoFactorRequiredException;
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
import mss.kanban.usersservice.application.port.out.EmailPort;
import mss.kanban.usersservice.application.port.out.TokenServicePort;
import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.domain.aggregate.RefreshTokenRevocationPolicy;
import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.aggregate.UserAccountPolicy;
import mss.kanban.usersservice.domain.entity.EmailVerification;
import mss.kanban.usersservice.domain.entity.RefreshToken;
import mss.kanban.usersservice.domain.entity.UserProfile;
import mss.kanban.usersservice.domain.repository.EmailVerificationRepository;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import mss.kanban.usersservice.domain.repository.UserProfileRepository;
import mss.kanban.usersservice.domain.repository.UserRepository;
import mss.kanban.usersservice.domain.repository.OAuthProviderRepository;
import mss.kanban.usersservice.domain.entity.OAuthProvider;
import mss.kanban.usersservice.application.command.SocialLoginCommand;
import mss.kanban.usersservice.domain.vo.VerificationPurpose;
import mss.kanban.security.config.SecurityProperties;
import mss.kanban.security.jwt.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthUseCaseService implements AuthUseCase {

    private static final String FORGOT_PASSWORD_MESSAGE =
            "If the email exists, a password reset link has been sent.";
    private static final String RESEND_VERIFICATION_MESSAGE =
            "If the account requires verification, a verification email has been sent.";
    private static final String LOGIN_FAILED_MESSAGE = "Email or password is invalid.";
    private static final String LOGOUT_SUCCESS_MESSAGE = "Logged out successfully.";

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final OAuthProviderRepository oauthProviderRepository;
    private final EmailVerificationRepository emailVerificationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenServicePort tokenService;
    private final EmailPort emailService;
    private final AuthProperties authProperties;
    private final JwtUtil jwtUtil;
    private final SecurityProperties securityProperties;
    private final AuditLogUseCase auditLog;
    private final TwoFactorUseCase twoFactorUseCase;

    @Override
    @Transactional
    public AuthTokenResult socialLogin(SocialLoginCommand command) {
        java.util.Optional<OAuthProvider> existing = oauthProviderRepository
                .findByProviderAndProviderUserId(command.provider(), command.providerUserId());

        User user;
        if (existing.isPresent()) {
            user = userRepository.findByIdAndDeletedAtIsNull(existing.get().getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        } else {
            java.util.Optional<User> byEmail = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(command.email());

            if (byEmail.isPresent()) {
                user = byEmail.get();
            } else {
                user = User.createFromSocial(command.email(), command.displayName());
                user = userRepository.save(user);

                UserProfile profile = UserProfile.createDefault(user.getId(), command.displayName());
                userProfileRepository.save(profile);
            }

            OAuthProvider oauthProvider = new OAuthProvider();
            oauthProvider.setUserId(user.getId());
            oauthProvider.setProvider(command.provider());
            oauthProvider.setProviderUserId(command.providerUserId());
            oauthProviderRepository.save(oauthProvider);
        }

        OffsetDateTime now = OffsetDateTime.now();
        user.recordLogin(now);
        userRepository.save(user);

        AuthTokenResult result = issueRefreshToken(user, "OAuth2 Social Login", null, now);
        auditLog.record(user.getId(), "SOCIAL_LOGIN", "OAuth2 Social Login", null);
        return result;
    }

    @Override
    @Transactional
    public AuthTokenResult login(LoginCommand command) {
        String email = UserAccountPolicy.normalizeEmail(command.email());
        User user = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .filter(User::isActive)
                .orElseThrow(() -> new IllegalArgumentException(LOGIN_FAILED_MESSAGE));

        if (!StringUtils.hasText(user.getPasswordHash())
                || !passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException(LOGIN_FAILED_MESSAGE);
        }
        if (!user.isEmailVerified()) {
            throw new IllegalArgumentException(LOGIN_FAILED_MESSAGE);
        }

        if (twoFactorUseCase.isEnabled(user.getId())) {
            if (!StringUtils.hasText(command.twoFactorCode())) {
                throw new TwoFactorRequiredException("Two-factor authentication code is required.");
            }
            if (!twoFactorUseCase.verifyForLogin(user.getId(), command.twoFactorCode())) {
                throw new IllegalArgumentException("Invalid two-factor authentication code.");
            }
        }

        OffsetDateTime now = OffsetDateTime.now();
        user.recordLogin(now);
        userRepository.save(user);
        AuthTokenResult result = issueRefreshToken(user, trimToNull(command.deviceInfo(), 500), resolveIpAddress(command.ipAddress()), now);
        auditLog.record(user.getId(), "LOGIN", command.deviceInfo(), command.ipAddress());
        return result;
    }

    @Override
    @Transactional
    public UserResult register(RegisterCommand command) {
        String email = UserAccountPolicy.normalizeEmail(command.email());
        if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = User.register(email, passwordEncoder.encode(command.password()));
        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUserId(savedUser.getId());
        profile.setDisplayName(UserAccountPolicy.resolveDisplayName(command.displayName(), email));
        UserProfile savedProfile = userProfileRepository.save(profile);

        String rawToken = createVerification(savedUser.getId(), VerificationPurpose.REGISTER,
                OffsetDateTime.now().plus(authProperties.getToken().getEmailVerificationTtl()));
        emailService.sendVerificationEmail(email, rawToken);

        return UserResult.from(savedUser, savedProfile);
    }

    @Override
    @Transactional
    public AuthTokenResult refresh(RefreshTokenCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        RefreshToken refreshToken = findRefreshToken(command.refreshToken());
        ensureRefreshTokenNotExpired(refreshToken, now);

        User user = userRepository.findByIdAndDeletedAtIsNull(refreshToken.getUserId())
                .filter(User::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("User", refreshToken.getUserId()));
        if (!user.isEmailVerified()) {
            revokeActiveRefreshTokens(user.getId(), now);
            throw new IllegalArgumentException("Refresh token is invalid or revoked.");
        }

        refreshToken.setRevokedAt(now);
        refreshTokenRepository.save(refreshToken);
        return issueRefreshToken(user, refreshToken.getDeviceInfo(), refreshToken.getIpAddress(), now);
    }

    @Override
    @Transactional
    public String logout(LogoutCommand command) {
        RefreshToken refreshToken = findRefreshToken(command.refreshToken());
        refreshToken.setRevokedAt(OffsetDateTime.now());
        refreshTokenRepository.save(refreshToken);
        auditLog.record(refreshToken.getUserId(), "LOGOUT", null, null);
        return LOGOUT_SUCCESS_MESSAGE;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResult> listSessions(String userId) {
        return refreshTokenRepository
                .findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, OffsetDateTime.now())
                .stream()
                .map(SessionResult::from)
                .toList();
    }

    @Override
    @Transactional
    public String revokeSession(String userId, String sessionId) {
        RefreshToken refreshToken = refreshTokenRepository.findById(sessionId)
                .filter(token -> token.getUserId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));
        if (refreshToken.getRevokedAt() == null) {
            refreshToken.setRevokedAt(OffsetDateTime.now());
            refreshTokenRepository.save(refreshToken);
        }
        auditLog.record(userId, "SESSION_REVOKED", refreshToken.getDeviceInfo(), null);
        return "Session revoked successfully.";
    }

    @Override
    @Transactional
    public String verifyEmail(String token) {
        EmailVerification verification = findActiveVerification(token, VerificationPurpose.REGISTER);
        OffsetDateTime now = OffsetDateTime.now();
        ensureNotExpired(verification, now);

        User user = userRepository.findByIdAndDeletedAtIsNull(verification.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", verification.getUserId()));

        user.verifyEmail();
        verification.setUsedAt(now);
        userRepository.save(user);
        emailVerificationRepository.save(verification);
        return "Email verified successfully.";
    }

    @Override
    @Transactional
    public String verifyChangeEmail(String token) {
        EmailVerification verification = findActiveVerification(token, VerificationPurpose.CHANGE_EMAIL);
        OffsetDateTime now = OffsetDateTime.now();
        ensureNotExpired(verification, now);

        String newEmail = UserAccountPolicy.normalizeEmail(verification.getTargetEmail());
        User user = userRepository.findByIdAndDeletedAtIsNull(verification.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", verification.getUserId()));
        if (!user.isActive()) {
            throw new IllegalArgumentException("User account is inactive.");
        }
        if (!user.getEmail().equalsIgnoreCase(newEmail)
                && userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(newEmail)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        user.changeEmail(newEmail);
        verification.setUsedAt(now);
        userRepository.save(user);
        emailVerificationRepository.save(verification);
        return "Email changed successfully.";
    }

    @Override
    @Transactional
    public String forgotPassword(ForgotPasswordCommand command) {
        String email = UserAccountPolicy.normalizeEmail(command.email());
        userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .filter(User::isActive)
                .ifPresent(user -> {
                    markActiveTokensUsed(user.getId(), VerificationPurpose.RESET_PASSWORD);
                    String rawToken = createVerification(user.getId(), VerificationPurpose.RESET_PASSWORD,
                            OffsetDateTime.now().plus(authProperties.getToken().getResetPasswordTtl()));
                    emailService.sendResetPasswordEmail(email, rawToken);
                });

        return FORGOT_PASSWORD_MESSAGE;
    }

    @Override
    @Transactional
    public String resetPassword(ResetPasswordCommand command) {
        EmailVerification verification = findActiveVerification(command.token(), VerificationPurpose.RESET_PASSWORD);
        OffsetDateTime now = OffsetDateTime.now();
        ensureNotExpired(verification, now);

        User user = userRepository.findByIdAndDeletedAtIsNull(verification.getUserId())
                .filter(User::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("User", verification.getUserId()));

        user.changePassword(passwordEncoder.encode(command.newPassword()));
        revokeActiveRefreshTokens(user.getId(), now);
        verification.setUsedAt(now);
        userRepository.save(user);
        emailVerificationRepository.save(verification);
        return "Password reset successfully.";
    }

    @Override
    @Transactional
    public String resendVerification(ResendVerificationCommand command) {
        String email = UserAccountPolicy.normalizeEmail(command.email());
        userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .filter(User::isActive)
                .filter(user -> !user.isEmailVerified())
                .ifPresent(user -> {
                    markActiveTokensUsed(user.getId(), VerificationPurpose.REGISTER);
                    String rawToken = createVerification(user.getId(), VerificationPurpose.REGISTER,
                            OffsetDateTime.now().plus(authProperties.getToken().getEmailVerificationTtl()));
                    emailService.sendVerificationEmail(email, rawToken);
                });

        return RESEND_VERIFICATION_MESSAGE;
    }

    private EmailVerification findActiveVerification(String rawToken, VerificationPurpose purpose) {
        if (!StringUtils.hasText(rawToken)) {
            throw new IllegalArgumentException("Token is required.");
        }
        String tokenHash = tokenService.hashToken(rawToken.trim());
        return emailVerificationRepository.findByTokenHashAndTypeAndUsedAtIsNull(tokenHash, purpose.code())
                .orElseThrow(() -> new IllegalArgumentException("Token is invalid or already used."));
    }

    private void ensureNotExpired(EmailVerification verification, OffsetDateTime now) {
        if (!verification.getExpiresAt().isAfter(now)) {
            verification.setUsedAt(now);
            emailVerificationRepository.save(verification);
            throw new IllegalArgumentException("Token has expired.");
        }
    }

    private RefreshToken findRefreshToken(String rawToken) {
        if (!StringUtils.hasText(rawToken)) {
            throw new IllegalArgumentException("Refresh token is required.");
        }

        String tokenHash = tokenService.hashToken(rawToken.trim());
        return refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(tokenHash)
                .orElseGet(() -> handleRefreshTokenReuse(tokenHash));
    }

    private void ensureRefreshTokenNotExpired(RefreshToken refreshToken, OffsetDateTime now) {
        if (!refreshToken.getExpiresAt().isAfter(now)) {
            refreshToken.setRevokedAt(now);
            refreshTokenRepository.save(refreshToken);
            throw new IllegalArgumentException("Refresh token has expired.");
        }
    }

    private AuthTokenResult issueRefreshToken(
            User user,
            String deviceInfo,
            InetAddress ipAddress,
            OffsetDateTime issuedAt
    ) {
        String rawRefreshToken = tokenService.generateRawToken();
        OffsetDateTime refreshExpiresAt = issuedAt.plus(authProperties.getToken().getRefreshTokenTtl());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(tokenService.hashToken(rawRefreshToken));
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setExpiresAt(refreshExpiresAt);
        refreshTokenRepository.save(refreshToken);

        return buildTokenResult(user, rawRefreshToken, refreshExpiresAt, issuedAt);
    }

    private RefreshToken handleRefreshTokenReuse(String tokenHash) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid or revoked."));
        revokeActiveRefreshTokens(refreshToken.getUserId(), OffsetDateTime.now());
        throw new IllegalArgumentException("Refresh token is invalid or revoked.");
    }

    private String createVerification(String userId, VerificationPurpose purpose, OffsetDateTime expiresAt) {
        return createVerification(userId, purpose, null, expiresAt);
    }

    private String createVerification(String userId, VerificationPurpose purpose, String targetEmail, OffsetDateTime expiresAt) {
        String rawToken = tokenService.generateRawToken();

        EmailVerification verification = new EmailVerification();
        verification.setUserId(userId);
        verification.setType(purpose.code());
        verification.setTargetEmail(targetEmail);
        verification.setTokenHash(tokenService.hashToken(rawToken));
        verification.setExpiresAt(expiresAt);
        emailVerificationRepository.save(verification);

        return rawToken;
    }

    private void markActiveTokensUsed(String userId, VerificationPurpose purpose) {
        OffsetDateTime now = OffsetDateTime.now();
        emailVerificationRepository.findAllByUserIdAndTypeAndUsedAtIsNull(userId, purpose.code())
                .forEach(verification -> {
                    verification.setUsedAt(now);
                    emailVerificationRepository.save(verification);
                });
    }

    private void revokeActiveRefreshTokens(String userId, OffsetDateTime revokedAt) {
        var refreshTokens = refreshTokenRepository.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, revokedAt);
        RefreshTokenRevocationPolicy.revokeAll(refreshTokens, revokedAt);
        refreshTokens.forEach(refreshTokenRepository::save);
    }

    private AuthTokenResult buildTokenResult(
            User user,
            String refreshToken,
            OffsetDateTime refreshExpiresAt,
            OffsetDateTime issuedAt
    ) {
        OffsetDateTime accessExpiresAt = issuedAt
                .plus(Duration.ofMillis(securityProperties.getExpiration()));
        String name = userProfileRepository.findById(user.getId())
                .map(mss.kanban.usersservice.domain.entity.UserProfile::getDisplayName)
                .orElse("");
        return new AuthTokenResult(
                "Bearer",
                jwtUtil.generateToken(user.getId(), user.getRole(), name),
                accessExpiresAt,
                refreshToken,
                refreshExpiresAt
        );
    }

    private String trimToNull(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }

    private InetAddress resolveIpAddress(String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            return null;
        }

        String candidate = ipAddress.split(",")[0].trim();
        try {
            return InetAddress.getByName(candidate);
        } catch (UnknownHostException ex) {
            return null;
        }
    }
}
