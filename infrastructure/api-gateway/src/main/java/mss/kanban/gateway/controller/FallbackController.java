package mss.kanban.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user-service")
    public ResponseEntity<Map<String, Object>> userServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", 503,
                "message", "User Service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/board-service")
    public ResponseEntity<Map<String, Object>> boardServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", 503,
                "message", "Board Service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/task-service")
    public ResponseEntity<Map<String, Object>> taskServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", 503,
                "message", "Task Service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping("/notification-service")
    public ResponseEntity<Map<String, Object>> notificationServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", 503,
                "message", "Notification Service is temporarily unavailable.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
