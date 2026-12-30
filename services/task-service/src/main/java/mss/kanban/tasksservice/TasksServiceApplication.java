package mss.kanban.tasksservice;

import mss.kanban.common.config.JpaAuditingConfig;
import mss.kanban.common.exception.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;

import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import({ JpaAuditingConfig.class, GlobalExceptionHandler.class })
@EnableFeignClients(basePackages = "mss.kanban.tasksservice.infrastructure.feign")
public class TasksServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TasksServiceApplication.class, args);
    }

}
