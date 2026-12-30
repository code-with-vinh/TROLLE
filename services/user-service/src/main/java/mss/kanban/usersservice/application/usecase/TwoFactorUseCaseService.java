package mss.kanban.usersservice.application.usecase;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.usersservice.application.dto.TwoFactorSetupResult;
import mss.kanban.usersservice.application.dto.TwoFactorStatusResult;
import mss.kanban.usersservice.application.port.out.TokenServicePort;
import mss.kanban.usersservice.application.port.out.TotpPort;
import mss.kanban.usersservice.domain.aggregate.User;
import mss.kanban.usersservice.domain.entity.TwoFactorCredential;
import mss.kanban.usersservice.domain.entity.TwoFactorRecoveryCode;
import mss.kanban.usersservice.domain.repository.TwoFactorCredentialRepository;
import mss.kanban.usersservice.domain.repository.TwoFactorRecoveryCodeRepository;
import mss.kanban.usersservice.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TwoFactorUseCaseService implements TwoFactorUseCase {

    private static final int RECOVERY_CODE_COUNT = 10;
    private static final int RECOVERY_CODE_GROUPS = 2;
    private static final int RECOVERY_CODE_GROUP_LENGTH = 4;
    // Crockford-style alphabet: no ambiguous 0/O/1/I/L characters.
    private static final char[] RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final String ALREADY_ENABLED_MESSAGE = "Two-factor authentication is already enabled.";
    private static final String NOT_ENABLED_MESSAGE = "Two-factor authentication is not enabled.";
    private static final String NO_PENDING_SETUP_MESSAGE = "Start two-factor setup before confirming.";
    private static final String INVALID_CODE_MESSAGE = "Invalid verification code.";

    private final UserRepository userRepository;
    private final TwoFactorCredentialRepository credentialRepository;
    private final TwoFactorRecoveryCodeRepository recoveryCodeRepository;
    private final TotpPort totpPort;
    private final TokenServicePort tokenService;
    private final AuditLogUseCase auditLog;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional(readOnly = true)
    public TwoFactorStatusResult status(String userId) {
        return credentialRepository.findByUserId(userId)
                .map(credential -> new TwoFactorStatusResult(credential.isEnabled(), credential.getConfirmedAt()))
                .orElseGet(() -> new TwoFactorStatusResult(false, null));
    }

    @Override
    @Transactional
    public TwoFactorSetupResult setup(String userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        credentialRepository.findByUserId(userId).ifPresent(existing -> {
            if (existing.isEnabled()) {
                throw new IllegalArgumentException(ALREADY_ENABLED_MESSAGE);
            }
        });

        String secret = totpPort.generateSecret();
        TwoFactorCredential credential = TwoFactorCredential.pending(userId, secret);
        credentialRepository.save(credential);

        TotpPort.QrCode qrCode = totpPort.buildQrCode(secret, user.getEmail());
        return new TwoFactorSetupResult(secret, qrCode.dataUri(), qrCode.otpauthUri());
    }

    @Override
    @Transactional
    public List<String> enable(String userId, String code) {
        TwoFactorCredential credential = credentialRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException(NO_PENDING_SETUP_MESSAGE));
        if (credential.isEnabled()) {
            throw new IllegalArgumentException(ALREADY_ENABLED_MESSAGE);
        }
        if (!totpPort.verifyCode(credential.getSecret(), code)) {
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        credential.enable(OffsetDateTime.now());
        credentialRepository.save(credential);

        List<String> recoveryCodes = replaceRecoveryCodes(userId);
        auditLog.record(userId, "TWO_FACTOR_ENABLED", null, null);
        return recoveryCodes;
    }

    @Override
    @Transactional
    public String disable(String userId, String code) {
        TwoFactorCredential credential = enabledCredentialOrThrow(userId);
        if (!verifyTotpOrRecovery(credential, code)) {
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        recoveryCodeRepository.deleteByUserId(userId);
        credentialRepository.deleteByUserId(userId);
        auditLog.record(userId, "TWO_FACTOR_DISABLED", null, null);
        return "Two-factor authentication disabled.";
    }

    @Override
    @Transactional
    public List<String> regenerateRecoveryCodes(String userId, String code) {
        TwoFactorCredential credential = enabledCredentialOrThrow(userId);
        if (!verifyTotpOrRecovery(credential, code)) {
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        List<String> recoveryCodes = replaceRecoveryCodes(userId);
        auditLog.record(userId, "TWO_FACTOR_RECOVERY_CODES_REGENERATED", null, null);
        return recoveryCodes;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEnabled(String userId) {
        return credentialRepository.findByUserId(userId)
                .map(TwoFactorCredential::isEnabled)
                .orElse(false);
    }

    @Override
    @Transactional
    public boolean verifyForLogin(String userId, String code) {
        TwoFactorCredential credential = credentialRepository.findByUserId(userId).orElse(null);
        if (credential == null || !credential.isEnabled()) {
            return true;
        }
        return verifyTotpOrRecovery(credential, code);
    }

    // ── Helpers ──

    private TwoFactorCredential enabledCredentialOrThrow(String userId) {
        TwoFactorCredential credential = credentialRepository.findByUserId(userId)
                .filter(TwoFactorCredential::isEnabled)
                .orElseThrow(() -> new IllegalArgumentException(NOT_ENABLED_MESSAGE));
        return credential;
    }

    private boolean verifyTotpOrRecovery(TwoFactorCredential credential, String code) {
        if (!StringUtils.hasText(code)) {
            return false;
        }
        if (totpPort.verifyCode(credential.getSecret(), code)) {
            return true;
        }
        return consumeRecoveryCode(credential.getUserId(), code);
    }

    private boolean consumeRecoveryCode(String userId, String code) {
        String canonical = canonicalizeRecoveryCode(code);
        if (canonical.isEmpty()) {
            return false;
        }
        String hash = tokenService.hashToken(canonical);
        return recoveryCodeRepository.findByUserIdAndCodeHashAndUsedAtIsNull(userId, hash)
                .map(recoveryCode -> {
                    recoveryCode.setUsedAt(OffsetDateTime.now());
                    recoveryCodeRepository.save(recoveryCode);
                    return true;
                })
                .orElse(false);
    }

    private List<String> replaceRecoveryCodes(String userId) {
        recoveryCodeRepository.deleteByUserId(userId);

        List<String> rawCodes = new ArrayList<>(RECOVERY_CODE_COUNT);
        List<TwoFactorRecoveryCode> entities = new ArrayList<>(RECOVERY_CODE_COUNT);
        for (int i = 0; i < RECOVERY_CODE_COUNT; i++) {
            String raw = generateRecoveryCode();
            rawCodes.add(raw);
            entities.add(TwoFactorRecoveryCode.of(userId, tokenService.hashToken(canonicalizeRecoveryCode(raw))));
        }
        recoveryCodeRepository.saveAll(entities);
        return rawCodes;
    }

    private String generateRecoveryCode() {
        StringBuilder builder = new StringBuilder();
        for (int group = 0; group < RECOVERY_CODE_GROUPS; group++) {
            if (group > 0) {
                builder.append('-');
            }
            for (int i = 0; i < RECOVERY_CODE_GROUP_LENGTH; i++) {
                builder.append(RECOVERY_ALPHABET[secureRandom.nextInt(RECOVERY_ALPHABET.length)]);
            }
        }
        return builder.toString();
    }

    /** Normalize a recovery code for hashing/comparison: strip non-alphanumerics, upper-case. */
    private String canonicalizeRecoveryCode(String code) {
        return code == null ? "" : code.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }
}
