package mss.kanban.realtime.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "realtime")
public class RealtimeProperties {

    private Websocket websocket = new Websocket();
    private Board board = new Board();

    @Data
    public static class Websocket {
        private List<String> allowedOriginPatterns = new ArrayList<>(List.of("*"));
    }

    @Data
    public static class Board {
        private boolean enforceSubscriptionPermission = true;
    }
}
