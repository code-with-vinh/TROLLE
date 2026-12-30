package mss.kanban.usersservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.usersservice.api.dto.AuthMessageResponse;
import mss.kanban.usersservice.api.dto.TwoFactorRecoveryCodesResponse;
import mss.kanban.usersservice.api.dto.TwoFactorSetupResponse;
import mss.kanban.usersservice.api.dto.TwoFactorStatusResponse;
import mss.kanban.usersservice.api.dto.TwoFactorVerifyRequest;
import mss.kanban.usersservice.application.dto.TwoFactorSetupResult;
import mss.kanban.usersservice.application.dto.TwoFactorStatusResult;
import mss.kanban.usersservice.application.usecase.TwoFactorUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/2fa")
@RequiredArgsConstructor
@Tag(name = "Two-Factor Authentication", description = "TOTP-based two-factor authentication management APIs")
public class TwoFactorController {

    private final TwoFactorUseCase twoFactorUseCase;

    @GetMapping
    @Operation(summary = "2FA status", description = "Whether two-factor authentication is enabled for the current user.")
    public ResponseEntity<ApiResponse<TwoFactorStatusResponse>> status(
            @RequestHeader("X-User-Id") String userId) {
        TwoFactorStatusResult result = twoFactorUseCase.status(userId);
        return ResponseEntity.ok(ApiResponse.success(
                new TwoFactorStatusResponse(result.enabled(), result.confirmedAt())));
    }

    @PostMapping("/setup")
    @Operation(summary = "Start 2FA setup", description = "Generate a pending TOTP secret and return it with a QR code to scan.")
    public ResponseEntity<ApiResponse<TwoFactorSetupResponse>> setup(
            @RequestHeader("X-User-Id") String userId) {
        TwoFactorSetupResult result = twoFactorUseCase.setup(userId);
        return ResponseEntity.ok(ApiResponse.success(
                new TwoFactorSetupResponse(result.secret(), result.qrCodeDataUri(), result.otpauthUri())));
    }

    @PostMapping("/enable")
    @Operation(summary = "Confirm 2FA", description = "Verify a TOTP code to enable 2FA; returns one-time recovery codes.")
    public ResponseEntity<ApiResponse<TwoFactorRecoveryCodesResponse>> enable(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody TwoFactorVerifyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new TwoFactorRecoveryCodesResponse(twoFactorUseCase.enable(userId, request.code()))));
    }

    @PostMapping("/disable")
    @Operation(summary = "Disable 2FA", description = "Verify a TOTP or recovery code, then disable 2FA and wipe the secret.")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> disable(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody TwoFactorVerifyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(twoFactorUseCase.disable(userId, request.code()))));
    }

    @PostMapping("/recovery-codes")
    @Operation(summary = "Regenerate recovery codes", description = "Verify a TOTP or recovery code, then issue a fresh set of recovery codes.")
    public ResponseEntity<ApiResponse<TwoFactorRecoveryCodesResponse>> regenerateRecoveryCodes(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody TwoFactorVerifyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                new TwoFactorRecoveryCodesResponse(twoFactorUseCase.regenerateRecoveryCodes(userId, request.code()))));
    }
}
