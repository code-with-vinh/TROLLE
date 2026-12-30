package mss.kanban.usersservice.infrastructure.persistence;

import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.EmailVerification;
import mss.kanban.usersservice.domain.entity.OAuthProvider;
import mss.kanban.usersservice.domain.entity.RefreshToken;
import mss.kanban.usersservice.domain.entity.UserProfile;
import mss.kanban.usersservice.infrastructure.persistence.entity.EmailVerificationJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.entity.OAuthProviderJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.entity.UserJpaEntity;
import mss.kanban.usersservice.infrastructure.persistence.entity.UserProfileJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public User toDomain(UserJpaEntity source) {
        User target = new User();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setEmail(source.getEmail());
        target.setPasswordHash(source.getPasswordHash());
        target.setRole(source.getRole());
        target.setActive(source.isActive());
        target.setEmailVerified(source.isEmailVerified());
        target.setLastLoginAt(source.getLastLoginAt());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public UserJpaEntity toJpa(User source) {
        UserJpaEntity target = new UserJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setEmail(source.getEmail());
        target.setPasswordHash(source.getPasswordHash());
        target.setRole(source.getRole());
        target.setActive(source.isActive());
        target.setEmailVerified(source.isEmailVerified());
        target.setLastLoginAt(source.getLastLoginAt());
        target.setDeletedAt(source.getDeletedAt());
        return target;
    }

    public UserProfile toDomain(UserProfileJpaEntity source) {
        UserProfile target = new UserProfile();
        target.setUserId(source.getUserId());
        target.setDisplayName(source.getDisplayName());
        target.setFullName(source.getFullName());
        target.setAvatarUrl(source.getAvatarUrl());
        target.setBio(source.getBio());
        target.setJobTitle(source.getJobTitle());
        target.setPhoneNumber(source.getPhoneNumber());
        target.setTimezone(source.getTimezone());
        target.setLocale(source.getLocale());
        target.setOnboardedAt(source.getOnboardedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    public UserProfileJpaEntity toJpa(UserProfile source) {
        UserProfileJpaEntity target = new UserProfileJpaEntity();
        target.setUserId(source.getUserId());
        target.setDisplayName(source.getDisplayName());
        target.setFullName(source.getFullName());
        target.setAvatarUrl(source.getAvatarUrl());
        target.setBio(source.getBio());
        target.setJobTitle(source.getJobTitle());
        target.setPhoneNumber(source.getPhoneNumber());
        target.setTimezone(source.getTimezone());
        target.setLocale(source.getLocale());
        target.setOnboardedAt(source.getOnboardedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    public RefreshToken toDomain(RefreshTokenJpaEntity source) {
        RefreshToken target = new RefreshToken();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setTokenHash(source.getTokenHash());
        target.setDeviceInfo(source.getDeviceInfo());
        target.setIpAddress(source.getIpAddress());
        target.setExpiresAt(source.getExpiresAt());
        target.setRevokedAt(source.getRevokedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public RefreshTokenJpaEntity toJpa(RefreshToken source) {
        RefreshTokenJpaEntity target = new RefreshTokenJpaEntity();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setTokenHash(source.getTokenHash());
        target.setDeviceInfo(source.getDeviceInfo());
        target.setIpAddress(source.getIpAddress());
        target.setExpiresAt(source.getExpiresAt());
        target.setRevokedAt(source.getRevokedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public EmailVerification toDomain(EmailVerificationJpaEntity source) {
        EmailVerification target = new EmailVerification();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setTokenHash(source.getTokenHash());
        target.setType(source.getType());
        target.setTargetEmail(source.getTargetEmail());
        target.setExpiresAt(source.getExpiresAt());
        target.setUsedAt(source.getUsedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public EmailVerificationJpaEntity toJpa(EmailVerification source) {
        EmailVerificationJpaEntity target = new EmailVerificationJpaEntity();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setTokenHash(source.getTokenHash());
        target.setType(source.getType());
        target.setTargetEmail(source.getTargetEmail());
        target.setExpiresAt(source.getExpiresAt());
        target.setUsedAt(source.getUsedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public OAuthProvider toDomain(OAuthProviderJpaEntity source) {
        OAuthProvider target = new OAuthProvider();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setProvider(source.getProvider());
        target.setProviderUserId(source.getProviderUserId());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public OAuthProviderJpaEntity toJpa(OAuthProvider source) {
        OAuthProviderJpaEntity target = new OAuthProviderJpaEntity();
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setProvider(source.getProvider());
        target.setProviderUserId(source.getProviderUserId());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }
}
