package mss.kanban.notificationservice.domain.repository;

/**
 * Framework-agnostic pagination request used by domain ports.
 * Keeps the domain layer free of Spring Data types.
 */
public record PageQuery(int page, int size) {

    public PageQuery {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 20;
        }
    }
}
