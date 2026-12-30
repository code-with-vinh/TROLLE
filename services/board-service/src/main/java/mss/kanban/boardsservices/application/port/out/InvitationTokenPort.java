package mss.kanban.boardsservices.application.port.out;

public interface InvitationTokenPort {
    String generateRawToken();
    String hashToken(String rawToken);
}
