package mss.kanban.boardsservices;

import mss.kanban.common.config.JpaAuditingConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = {"mss.kanban.boardsservices", "mss.kanban.common"})
@Import(JpaAuditingConfig.class)
public class BoardsServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoardsServicesApplication.class, args);
    }

}
