package mss.kanban.tasksservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "task")
public class TaskProperties {

    private Board board = new Board();

    @Data
    public static class Board {
        private boolean enforceBoardPermission = true;
    }
}
