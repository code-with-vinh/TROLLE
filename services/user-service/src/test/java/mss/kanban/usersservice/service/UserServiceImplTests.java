package mss.kanban.usersservice.service;

import mss.kanban.usersservice.application.command.ChangePasswordCommand;
import mss.kanban.usersservice.application.command.BatchUsersQuery;
import mss.kanban.usersservice.config.AuthProperties;
import mss.kanban.usersservice.domain.entity.RefreshToken;
import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.UserProfile;
import mss.kanban.usersservice.domain.repository.EmailVerificationRepository;
import mss.kanban.usersservice.domain.repository.RefreshTokenRepository;
import mss.kanban.usersservice.domain.repository.UserProfileRepository;
import mss.kanban.usersservice.domain.repository.UserRepository;
import mss.kanban.usersservice.domain.repository.UserSearchView;
import mss.kanban.usersservice.application.port.out.EmailPort;
import mss.kanban.usersservice.application.port.out.FileStoragePort;
import mss.kanban.usersservice.application.port.out.TokenServicePort;
import mss.kanban.usersservice.application.usecase.AuditLogUseCase;
import mss.kanban.usersservice.application.usecase.UserUseCaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUseCaseServiceTests {

    private static final String USER_ID = "user-1";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private EmailVerificationRepository emailVerificationRepository;

    @Mock
    private TokenServicePort tokenService;

    @Mock
    private EmailPort emailService;

    @Mock
    private AuthProperties authProperties;

    @Mock
    private FileStoragePort fileStorage;

    @Mock
    private AuditLogUseCase auditLog;

    private UserUseCaseService userService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserUseCaseService(
                userRepository,
                userProfileRepository,
                refreshTokenRepository,
                emailVerificationRepository,
                tokenService,
                emailService,
                authProperties,
                passwordEncoder,
                fileStorage,
                auditLog
        );
    }

    @Test
    void searchUsersForInviteReturnsTopMatches() {
        UserSearchView candidate = new UserSearchView(
                USER_ID,
                "test@example.com",
                "tester",
                "Test User",
                "https://cdn.example/avatar.png"
        );
        when(userRepository.existsByIdAndActiveTrueAndDeletedAtIsNull(USER_ID)).thenReturn(true);
        when(userRepository.searchUsersForInvite("test", Pageable.ofSize(10)))
                .thenReturn(List.of(candidate));

        var results = userService.searchUsersForInvite(USER_ID, " test ");

        assertThat(results).containsExactly(candidate);
    }

    @Test
    void searchUsersForInviteRejectsBlankQuery() {
        when(userRepository.existsByIdAndActiveTrueAndDeletedAtIsNull(USER_ID)).thenReturn(true);

        assertThatThrownBy(() -> userService.searchUsersForInvite(USER_ID, "  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Search query is required.");
    }

    @Test
    void searchUsersForInviteRequiresActiveRequester() {
        when(userRepository.existsByIdAndActiveTrueAndDeletedAtIsNull(USER_ID)).thenReturn(false);

        assertThatThrownBy(() -> userService.searchUsersForInvite(USER_ID, "test"))
                .isInstanceOf(mss.kanban.common.exception.AccessDeniedException.class)
                .hasMessage("Authenticated user context is required.");

        verify(userRepository, never()).searchUsersForInvite(any(), any(Pageable.class));
    }

    @Test
    void changePasswordRevokesActiveRefreshTokens() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setPasswordHash(passwordEncoder.encode("old-password"));

        RefreshToken activeToken = new RefreshToken();
        activeToken.setUserId(USER_ID);
        activeToken.setExpiresAt(OffsetDateTime.now().plusDays(1));

        when(userRepository.findByIdAndDeletedAtIsNull(USER_ID)).thenReturn(Optional.of(user));
        when(refreshTokenRepository.findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(eq(USER_ID), any(OffsetDateTime.class)))
                .thenReturn(List.of(activeToken));

        userService.changePassword(USER_ID, new ChangePasswordCommand("old-password", "new-password"));

        assertThat(passwordEncoder.matches("new-password", user.getPasswordHash())).isTrue();
        assertThat(activeToken.getRevokedAt()).isNotNull();
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordRejectsIncorrectOldPassword() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setPasswordHash(passwordEncoder.encode("old-password"));
        when(userRepository.findByIdAndDeletedAtIsNull(USER_ID)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.changePassword(
                USER_ID,
                new ChangePasswordCommand("wrong-password", "new-password")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Incorrect old password.");

        verify(refreshTokenRepository, never()).findAllByUserIdAndRevokedAtIsNullAndExpiresAtAfter(eq(USER_ID), any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUsersBatch_returnsInternalEmailAlongsideProfileFields() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setEmail("test@example.com");
        user.setActive(true);

        UserProfile profile = new UserProfile();
        profile.setUserId(USER_ID);
        profile.setDisplayName("tester");
        profile.setFullName("Test User");

        when(userRepository.findAllByIdInAndDeletedAtIsNull(List.of(USER_ID))).thenReturn(List.of(user));
        when(userProfileRepository.findAllByUserIdIn(List.of(USER_ID))).thenReturn(List.of(profile));

        var results = userService.getUsersBatch(new BatchUsersQuery(List.of(USER_ID)));

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().email()).isEqualTo("test@example.com");
        assertThat(results.getFirst().displayName()).isEqualTo("tester");
    }
}
