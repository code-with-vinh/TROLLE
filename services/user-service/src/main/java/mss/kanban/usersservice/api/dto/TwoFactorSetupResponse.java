package mss.kanban.usersservice.api.dto;

public record TwoFactorSetupResponse(
        String secret,
        String qrCodeDataUri,
        String otpauthUri
) {
}
