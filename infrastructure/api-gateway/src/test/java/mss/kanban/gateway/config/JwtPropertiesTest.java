package mss.kanban.gateway.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtPropertiesTest {

    @Test
    void storesConfiguredSecret() {
        JwtProperties properties = new JwtProperties();

        properties.setSecret("test-secret");

        assertThat(properties.getSecret()).isEqualTo("test-secret");
    }
}
