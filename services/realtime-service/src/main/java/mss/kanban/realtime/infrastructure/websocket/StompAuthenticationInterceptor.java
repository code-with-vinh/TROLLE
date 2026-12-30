package mss.kanban.realtime.infrastructure.websocket;

import lombok.RequiredArgsConstructor;
import mss.kanban.realtime.application.usecase.BoardSubscriptionUseCase;
import mss.kanban.security.jwt.JwtUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Principal;

@Component
@RequiredArgsConstructor
public class StompAuthenticationInterceptor implements ChannelInterceptor {

    private static final String BOARD_TOPIC_PREFIX = "/topic/board/";

    private final JwtUtil jwtUtil;
    private final BoardSubscriptionUseCase boardSubscriptionUseCase;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            authenticate(accessor);
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            authorizeSubscription(accessor);
        }

        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String token = extractBearerToken(accessor);
        if (!StringUtils.hasText(token) || !jwtUtil.isValid(token)) {
            throw new MessagingException("Invalid WebSocket JWT token.");
        }
        accessor.setUser(new StompPrincipal(jwtUtil.extractUserId(token)));
    }

    private void authorizeSubscription(StompHeaderAccessor accessor) {
        String destination = accessor.getDestination();
        if (!StringUtils.hasText(destination) || !destination.startsWith(BOARD_TOPIC_PREFIX)) {
            return;
        }

        Principal user = accessor.getUser();
        if (user == null || !StringUtils.hasText(user.getName())) {
            throw new MessagingException("WebSocket subscription requires authentication.");
        }

        String boardId = destination.substring(BOARD_TOPIC_PREFIX.length()).trim();
        if (!boardSubscriptionUseCase.canSubscribeToBoard(user.getName(), boardId)) {
            throw new MessagingException("User is not allowed to subscribe to this board.");
        }
    }

    private String extractBearerToken(StompHeaderAccessor accessor) {
        String authorization = accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization)) {
            authorization = accessor.getFirstNativeHeader("Authorization");
        }
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }

        String token = accessor.getFirstNativeHeader("access_token");
        if (!StringUtils.hasText(token)) {
            token = accessor.getFirstNativeHeader("token");
        }
        return StringUtils.hasText(token) ? token.trim() : null;
    }
}
