package mss.kanban.usersservice.infrastructure;

import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.util.Utils;
import mss.kanban.usersservice.application.port.out.TotpPort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * RFC 6238 TOTP adapter backed by the {@code dev.samstevens.totp} library
 * (SHA1 / 6 digits / 30s period — the defaults every authenticator app expects).
 */
@Service
public class SamstevensTotpService implements TotpPort {

    private static final String ISSUER = "Kanban";
    private static final HashingAlgorithm ALGORITHM = HashingAlgorithm.SHA1;
    private static final int DIGITS = 6;
    private static final int PERIOD_SECONDS = 30;

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final QrGenerator qrGenerator = new ZxingPngQrGenerator();
    private final CodeVerifier codeVerifier =
            new DefaultCodeVerifier(new DefaultCodeGenerator(ALGORITHM), new SystemTimeProvider());

    @Override
    public String generateSecret() {
        return secretGenerator.generate();
    }

    @Override
    public QrCode buildQrCode(String secret, String accountName) {
        QrData data = new QrData.Builder()
                .label(accountName)
                .secret(secret)
                .issuer(ISSUER)
                .algorithm(ALGORITHM)
                .digits(DIGITS)
                .period(PERIOD_SECONDS)
                .build();
        try {
            byte[] image = qrGenerator.generate(data);
            String dataUri = Utils.getDataUriForImage(image, qrGenerator.getImageMimeType());
            return new QrCode(data.getUri(), dataUri);
        } catch (QrGenerationException ex) {
            throw new IllegalStateException("Failed to generate two-factor QR code.", ex);
        }
    }

    @Override
    public boolean verifyCode(String secret, String code) {
        return StringUtils.hasText(code) && codeVerifier.isValidCode(secret, code.trim());
    }
}
