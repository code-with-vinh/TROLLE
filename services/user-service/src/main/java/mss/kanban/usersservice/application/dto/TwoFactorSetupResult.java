package mss.kanban.usersservice.application.dto;

public record TwoFactorSetupResult(
        String secret,
        String qrCodeDataUri,
        String otpauthUri
) {
}
