package mss.kanban.usersservice.domain.aggregate;

import mss.kanban.usersservice.domain.vo.UserRole;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void register_setsDefaults() {
        User user = User.register("a@b.com", "hash");
        assertThat(user.getEmail()).isEqualTo("a@b.com");
        assertThat(user.getRole()).isEqualTo(UserRole.MEMBER.name());
        assertThat(user.isActive()).isTrue();
        assertThat(user.isEmailVerified()).isFalse();
    }

    @Test
    void verifyEmail_setsVerified() {
        User user = User.register("a@b.com", "hash");
        user.verifyEmail();
        assertThat(user.isEmailVerified()).isTrue();
    }

    @Test
    void verifyEmail_whenInactive_throws() {
        User user = User.register("a@b.com", "hash");
        user.deactivate(OffsetDateTime.now());
        assertThatThrownBy(user::verifyEmail).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changeEmail_setsEmailAndVerified() {
        User user = User.register("a@b.com", "hash");
        user.changeEmail("new@b.com");
        assertThat(user.getEmail()).isEqualTo("new@b.com");
        assertThat(user.isEmailVerified()).isTrue();
    }

    @Test
    void deactivate_setsInactiveAndDeletedAt() {
        User user = User.register("a@b.com", "hash");
        OffsetDateTime now = OffsetDateTime.now();
        user.deactivate(now);
        assertThat(user.isActive()).isFalse();
        assertThat(user.getDeletedAt()).isEqualTo(now);
    }

    @Test
    void canAuthenticate_trueOnlyWhenActiveVerifiedNotDeleted() {
        User user = User.register("a@b.com", "hash");
        assertThat(user.canAuthenticate()).isFalse();
        user.verifyEmail();
        assertThat(user.canAuthenticate()).isTrue();
        user.deactivate(OffsetDateTime.now());
        assertThat(user.canAuthenticate()).isFalse();
    }
}
