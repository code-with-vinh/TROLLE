package mss.kanban.tasksservice.application.support;

import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.security.RequiresBoardAccess;
import mss.kanban.tasksservice.application.port.out.BoardAccessPort;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class BoardAccessAspect {

    private final BoardAccessPort boardAccessPort;

    @Before("@annotation(requiresBoardAccess) && args(boardId, userId, ..)")
    public void checkAccess(JoinPoint jp, RequiresBoardAccess requiresBoardAccess,
                            String boardId, String userId) {
        if (!boardAccessPort.canViewBoard(userId, boardId)) {
            throw new AccessDeniedException("User " + userId + " cannot access board " + boardId);
        }
    }
}
