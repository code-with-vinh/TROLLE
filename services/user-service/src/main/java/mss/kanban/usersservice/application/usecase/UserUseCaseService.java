package mss.kanban.usersservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.usersservice.application.command.BatchUsersQuery;
import mss.kanban.usersservice.application.command.ChangeEmailCommand;
import mss.kanban.usersservice.application.command.ChangePasswordCommand;
import mss.kanban.usersservice.application.command.UpdateProfileCommand;
import mss.kanban.usersservice.application.dto.PublicUserResult;
import mss.kanban.usersservice.application.dto.UserResult;
import mss.kanban.usersservice.application.port.out.EmailPort;
import mss.kanban.usersservice.application.port.out.FileStoragePort;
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
import mss.kanban.usersservice.domain.repository.UserSearchView;
import mss.kanban.usersservice.domain.vo.VerificationPurpose;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserUseCaseService implements UserUseCase {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationRepository emailVerificationRepository;
    private final TokenServicePort tokenService;
    private final EmailPort emailService;
    private final AuthProperties authProperties;
    private final PasswordEncoder passwordEncoder;
    private final FileStoragePort fileStorage;
    private final AuditLogUseCase auditLog;

    @Override
    @Transactional
    public String requestEmailChange(String currentUserId, ChangeEmailCommand command) {
        User user = findActiveUser(currentUserId);
        String newEmail = UserAccountPolicy.normalizeEmail(command.newEmail());

        if (user.getEmail().equalsIgnoreCase(newEmail)) {
            throw new IllegalArgumentException("New email must be different from current email.");
        }
        if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(newEmail)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        markActiveChangeEmailTokensUsed(user.getId());
        String rawToken = createChangeEmailVerification(user.getId(), newEmail);
        emailService.sendChangeEmailVerificationEmail(newEmail, rawToken);
        auditLog.record(user.getId(), "EMAIL_CHANGE_REQUESTED", newEmail, null);

        return "If the new email is valid, a confirmation email has been sent.";
    }

    @Override
    @Transactional
    public String deactivateCurrentUser(String currentUserId) {
        User user = findActiveUser(currentUserId);
        OffsetDateTime now = OffsetDateTime.now();

        user.deactivate(now);
        refreshTokenRepository.findAllByUserIdAndRevokedAtIsNull(user.getId())
                .forEach(refreshToken -> refreshToken.setRevokedAt(now));
        emailVerificationRepository.findAllByUserIdAndTypeAndUsedAtIsNull(user.getId(), VerificationPurpose.CHANGE_EMAIL.code())
                .forEach(verification -> verification.setUsedAt(now));

        return "Account deactivated successfully.";
    }

    @Override
    @Transactional(readOnly = true)
    public PublicUserResult getPublicProfile(String userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserProfile profile = userProfileRepository.findById(user.getId()).orElse(null);
        return PublicUserResult.from(user, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicUserResult> getUsersBatch(BatchUsersQuery query) {
        List<String> distinctIds = query.userIds().stream()
                .filter(id -> id != null && !id.isBlank())
                .distinct()
                .toList();
        if (distinctIds.isEmpty()) {
            throw new IllegalArgumentException("userIds must contain at least one non-blank id.");
        }

        Map<String, UserProfile> profilesByUserId = userProfileRepository.findAllByUserIdIn(distinctIds).stream()
                .collect(Collectors.toMap(UserProfile::getUserId, Function.identity()));
        Map<String, Integer> orderById = new LinkedHashMap<>();
        for (int i = 0; i < distinctIds.size(); i++) {
            orderById.put(distinctIds.get(i), i);
        }

        return userRepository.findAllByIdInAndDeletedAtIsNull(distinctIds).stream()
                .filter(User::isActive)
                .sorted(Comparator.comparingInt(user -> orderById.getOrDefault(user.getId(), Integer.MAX_VALUE)))
                .map(user -> PublicUserResult.from(user, profilesByUserId.get(user.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResult getCurrentUser(String userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        return UserResult.from(user, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSearchView> searchUsersForInvite(String requesterUserId, String query) {
        requireActiveRequester(requesterUserId);

        if (!StringUtils.hasText(query)) {
            throw new IllegalArgumentException("Search query is required.");
        }

        return userRepository.searchUsersForInvite(query.trim(), PageRequest.of(0, 10));
    }

    @Override
    @Transactional
    public UserResult updateProfile(String userId, UpdateProfileCommand command) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));

        profile.setDisplayName(command.displayName().trim());
        profile.setFullName(command.fullName());
        profile.setBio(command.bio());
        profile.setJobTitle(command.jobTitle());
        profile.setPhoneNumber(command.phoneNumber());

        if (command.timezone() != null) {
            profile.setTimezone(command.timezone());
        }
        if (command.locale() != null) {
            profile.setLocale(command.locale());
        }

        UserProfile savedProfile = userProfileRepository.save(profile);
        return UserResult.from(user, savedProfile);
    }

    @Override
    @Transactional
    public UserResult completeOnboarding(String userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        if (profile.getOnboardedAt() == null) {
            profile.setOnboardedAt(OffsetDateTime.now());
            profile = userProfileRepository.save(profile);
        }
        return UserResult.from(user, profile);
    }

    @Override
    @Transactional
    public UserResult uploadAvatar(String userId, MultipartFile file) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));

        String avatarUrl = fileStorage.uploadFile(file, "kanban/avatars");

        profile.setAvatarUrl(avatarUrl);
        UserProfile savedProfile = userProfileRepository.save(profile);
        return UserResult.from(user, savedProfile);
    }

    @Override
    @Transactional
    public void changePassword(String userId, ChangePasswordCommand command) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!passwordEncoder.matches(command.oldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect old password.");
        }

        OffsetDateTime now = OffsetDateTime.now();
        user.changePassword(passwordEncoder.encode(command.newPassword()));
        revokeActiveRefreshTokens(userId, now);
        userRepository.save(user);
        auditLog.record(userId, "PASSWORD_CHANGED", null, null);
    }

    private User findActiveUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("X-User-Id header is required.");
        }
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private String createChangeEmailVerification(String userId, String targetEmail) {
        String rawToken = tokenService.generateRawToken();

        EmailVerification verification = new EmailVerification();
        verification.setUserId(userId);
        verification.setType(VerificationPurpose.CHANGE_EMAIL.code());
        verification.setTargetEmail(targetEmail);
        verification.setTokenHash(tokenService.hashToken(rawToken));
        verification.setExpiresAt(OffsetDateTime.now().plus(authProperties.getToken().getChangeEmailTtl()));
        emailVerificationRepository.save(verification);

        return rawToken;
    }

    private void markActiveChangeEmailTokensUsed(String userId) {
        OffsetDateTime now = OffsetDateTime.now();
        emailVerificationRepository.findAllByUserIdAndTypeAndUsedAtIsNull(userId, VerificationPurpose.CHANGE_EMAIL.code())
                .forEach(verification -> verification.setUsedAt(now));
    }

    private void revokeActiveRefreshTokens(String userId, OffsetDateTime revokedAt) {
        List<RefreshToken> activeTokens =
                refreshTokenRepository.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, revokedAt);
        RefreshTokenRevocationPolicy.revokeAll(activeTokens, revokedAt);
    }

    private void requireActiveRequester(String requesterUserId) {
        if (!StringUtils.hasText(requesterUserId)
                || !userRepository.existsByIdAndActiveTrueAndDeletedAtIsNull(requesterUserId.trim())) {
            throw new AccessDeniedException("Authenticated user context is required.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PublicUserResult getUserByEmail(String email) {
        User user = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email.trim())
                .filter(User::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        UserProfile profile = userProfileRepository.findById(user.getId()).orElse(null);
        return PublicUserResult.from(user, profile);
    }
}
