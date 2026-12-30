package mss.kanban.usersservice.application.port.out;

/**
 * Outbound port for TOTP (RFC 6238) operations: secret generation,
 * provisioning URI / QR rendering, and code verification.
 */
public interface TotpPort {

    String generateSecret();

    QrCode buildQrCode(String secret, String accountName);

    boolean verifyCode(String secret, String code);

    /**
     * @param otpauthUri the {@code otpauth://} provisioning URI (manual entry)
     * @param dataUri    a {@code data:image/png;base64,...} QR image of the URI
     */
    record QrCode(String otpauthUri, String dataUri) {
    }
}
