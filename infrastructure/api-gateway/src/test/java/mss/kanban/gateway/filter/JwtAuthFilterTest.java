package mss.kanban.gateway.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import mss.kanban.gateway.config.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class JwtAuthFilterTest {

    private static final String SECRET = "dGhpcyBpcyBhIHNlY3JldCBrZXkgdGhhdCBpcyBsb25nIGVub3VnaA==";

    private JwtAuthFilter filter;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        filter = new JwtAuthFilter(properties);
    }

    @Test
    void rejectsRequestWithoutBearerToken() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api").build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        filter.apply(new JwtAuthFilter.Config()).filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode().value()).isEqualTo(401);
        verify(chain, never()).filter(any());
    }

    @Test
    void rejectsInvalidBearerToken() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api")
                .header("Authorization", "Bearer invalid")
                .build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        filter.apply(new JwtAuthFilter.Config()).filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode().value()).isEqualTo(401);
        verify(chain, never()).filter(any());
    }

    @Test
    void validatesTokenAndReplacesSpoofedIdentityHeaders() {
        String token = Jwts.builder()
                .subject("user-1")
                .claim("role", "MEMBER")
                .claim("email", "user@example.com")
                .claim("name", "Test User")
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)))
                .compact();
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api")
                .header("Authorization", "Bearer " + token)
                .header("X-User-Id", "spoofed-user")
                .build());
        AtomicReference<org.springframework.web.server.ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = forwardedExchange -> {
            forwarded.set(forwardedExchange);
            return Mono.empty();
        };

        filter.apply(new JwtAuthFilter.Config()).filter(exchange, chain).block();

        assertThat(forwarded.get()).isNotNull();
        assertThat(forwarded.get().getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("user-1");
        assertThat(forwarded.get().getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("MEMBER");
        assertThat(forwarded.get().getRequest().getHeaders().getFirst("X-User-Email")).isEqualTo("user@example.com");
        assertThat(forwarded.get().getRequest().getHeaders().getFirst("X-User-Name")).isEqualTo("Test User");
    }
}
