package mss.kanban.boardsservices.application.port.out;

public interface LexoRankPort {
    String initial();
    String after(String position);
    String between(String before, String after);
}
