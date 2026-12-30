package mss.kanban.usersservice;

import mss.kanban.common.config.JpaAuditingConfig;
import mss.kanban.common.exception.GlobalExceptionHandler;
import mss.kanban.security.config.SecurityProperties;
import mss.kanban.security.jwt.JwtUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(SecurityProperties.class)
@Import({ JpaAuditingConfig.class, GlobalExceptionHandler.class, JwtUtil.class })
public class UsersServiceApplication {

    static {
        loadLocalEnvironmentIfNeeded();
    }

    private static void loadLocalEnvironmentIfNeeded() {
        if (!shouldLoadLocalEnvironment()) {
            return;
        }

        java.util.List<String> candidateNames = java.util.List.of(".env.local", ".env");
        java.util.Set<String> loadedKeys = new java.util.HashSet<>();

        for (String candidateName : candidateNames) {
            java.io.File envFile = findEnvFile(new java.io.File("."), candidateName);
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
                    if (key.isEmpty() || loadedKeys.contains(key)) {
                        continue;
                    }

                    String value = line.substring(eqIdx + 1).trim();
                    if ((value.startsWith("\"") && value.endsWith("\""))
                            || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }

                    if (System.getProperty(key) == null && System.getenv(key) == null) {
                        System.setProperty(key, value);
                    }
                    loadedKeys.add(key);
                }
            } catch (java.io.IOException e) {
                System.err.println("Failed to load local environment file " + envFile.getAbsolutePath() + ": " + e.getMessage());
            }
        }
    }

    private static boolean shouldLoadLocalEnvironment() {
        String activeProfiles = System.getProperty("spring.profiles.active", System.getenv("SPRING_PROFILES_ACTIVE"));
        if (activeProfiles != null) {
            for (String profile : activeProfiles.split(",")) {
                if ("local".equalsIgnoreCase(profile.trim()) || "dev".equalsIgnoreCase(profile.trim())) {
                    return true;
                }
            }
        }

        String configServerUrl = System.getProperty("CONFIG_SERVER_URL", System.getenv("CONFIG_SERVER_URL"));
        return configServerUrl == null
                || configServerUrl.isBlank()
                || configServerUrl.contains("localhost")
                || configServerUrl.contains("127.0.0.1");
    }

    private static java.io.File findEnvFile(java.io.File currentDir, String fileName) {
        java.io.File dir = currentDir;
        for (int i = 0; i < 5 && dir != null; i++) {
            java.io.File file = new java.io.File(dir, fileName);
            if (file.exists()) {
                return file;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    public static void main(String[] args) {
        SpringApplication.run(UsersServiceApplication.class, args);
    }

}
