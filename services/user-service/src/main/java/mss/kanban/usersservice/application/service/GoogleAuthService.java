package mss.kanban.usersservice.application.service;

import org.springframework.core.env.Environment;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
public class GoogleAuthService {
    private final RestClient restClient = RestClient.create();
    private final Environment environment;

    public GoogleAuthService(Environment environment) {
        this.environment = environment;
    }

    public record GoogleProfile(String id, String email, String name, String picture) {}

    public GoogleProfile verifyToken(String idToken) {
        String googleClientId = resolveGoogleClientId();
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Đăng nhập Google chưa được cấu hình.");
        }

        try {
            Map<?, ?> body = restClient.get()
                    .uri("https://www.googleapis.com/oauth2/v3/userinfo")
                    .header("Authorization", "Bearer " + idToken)
                    .retrieve()
                    .body(Map.class);

            if (body == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mã đăng nhập Google không hợp lệ hoặc đã hết hạn.");
            }

            String email = (String) body.get("email");
            String sub = (String) body.get("sub");
            
            Object emailVerifiedObj = body.get("email_verified");
            boolean emailVerified = false;
            if (emailVerifiedObj instanceof Boolean) {
                emailVerified = (Boolean) emailVerifiedObj;
            } else if (emailVerifiedObj instanceof String) {
                emailVerified = "true".equalsIgnoreCase((String) emailVerifiedObj);
            }

            if (email == null || !emailVerified || sub == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mã đăng nhập Google không hợp lệ hoặc email chưa xác minh.");
            }

            String name = (String) body.get("name");
            String picture = (String) body.get("picture");

            return new GoogleProfile(sub, email.toLowerCase().trim(), name, picture);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không thể xác thực token với máy chủ Google.");
        }
    }

    private String resolveGoogleClientId() {
        String clientId = environment.getProperty("spring.security.oauth2.client.registration.google.client-id");
        if (clientId == null || clientId.isBlank()) {
            clientId = environment.getProperty("GOOGLE_CLIENT_ID");
        }
        if (clientId == null || clientId.isBlank()) {
            clientId = System.getProperty("GOOGLE_CLIENT_ID");
        }
        if (clientId == null || clientId.isBlank()) {
            clientId = System.getenv("GOOGLE_CLIENT_ID");
        }
        if (clientId == null || clientId.isBlank()) {
            clientId = readLocalEnvValue("GOOGLE_CLIENT_ID");
        }
        return clientId;
    }

    private String readLocalEnvValue(String targetKey) {
        for (String fileName : java.util.List.of(".env.local", ".env")) {
            java.io.File envFile = findEnvFile(fileName);
            if (envFile == null || !envFile.exists()) {
                continue;
            }

            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(envFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    int eqIdx = line.indexOf('=');
                    if (eqIdx <= 0) {
                        continue;
                    }

                    String key = line.substring(0, eqIdx).trim();
                    if (!targetKey.equals(key)) {
                        continue;
                    }

                    String value = line.substring(eqIdx + 1).trim();
                    if ((value.startsWith("\"") && value.endsWith("\""))
                            || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    return value;
                }
            } catch (java.io.IOException ignored) {
                return null;
            }
        }
        return null;
    }

    private java.io.File findEnvFile(String fileName) {
        java.util.List<java.io.File> searchRoots = new java.util.ArrayList<>();
        searchRoots.add(new java.io.File("."));
        searchRoots.add(new java.io.File(System.getProperty("user.dir", ".")));

        try {
            java.net.URL location = GoogleAuthService.class.getProtectionDomain().getCodeSource().getLocation();
            if (location != null) {
                searchRoots.add(new java.io.File(location.toURI()));
            }
        } catch (java.net.URISyntaxException ignored) {
            // Ignore and keep searching from the working directory roots.
        }

        for (java.io.File root : searchRoots) {
            java.io.File dir = root.isFile() ? root.getParentFile() : root;
            for (int i = 0; i < 8 && dir != null; i++) {
                java.io.File file = new java.io.File(dir, fileName);
                if (file.exists()) {
                    return file;
                }
                dir = dir.getParentFile();
            }
        }

        return null;
    }
}
