package mss.kanban.boardsservices.domain.service;

import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoardAuthorizationServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private BoardMemberRepository boardMemberRepository;

    @InjectMocks
    private BoardAuthorizationService authorizationService;

    @Test
    void requireBoardExists_whenNotExists_throwsResourceNotFound() {
        when(boardRepository.existsById("board-1")).thenReturn(false);

        assertThatThrownBy(() -> authorizationService.requireBoardExists("board-1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void requireBoardExists_whenExists_doesNotThrow() {
        when(boardRepository.existsById("board-1")).thenReturn(true);

        authorizationService.requireBoardExists("board-1");

        verify(boardRepository).existsById("board-1");
    }

    @Test
    void requireMember_whenNotMember_throwsAccessDenied() {
        when(boardMemberRepository.existsByBoardIdAndUserId("board-1", "user-1")).thenReturn(false);

        assertThatThrownBy(() -> authorizationService.requireMember("board-1", "user-1"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireMember_whenMember_doesNotThrow() {
        when(boardMemberRepository.existsByBoardIdAndUserId("board-1", "user-1")).thenReturn(true);

        authorizationService.requireMember("board-1", "user-1");

        verify(boardMemberRepository).existsByBoardIdAndUserId("board-1", "user-1");
    }

    @Test
    void requireAdmin_whenNotAdmin_throwsAccessDenied() {
        BoardMember member = new BoardMember();
        member.setUserId("user-1");
        member.setRole("MEMBER");

        when(boardMemberRepository.findByBoardIdAndUserId("board-1", "user-1"))
                .thenReturn(Optional.of(member));

        assertThatThrownBy(() -> authorizationService.requireAdmin("board-1", "user-1"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireAdmin_whenAdmin_returnsMembership() {
        BoardMember member = new BoardMember();
        member.setUserId("user-1");
        member.setRole("ADMIN");

        when(boardMemberRepository.findByBoardIdAndUserId("board-1", "user-1"))
                .thenReturn(Optional.of(member));

        assertThat(authorizationService.requireAdmin("board-1", "user-1")).isSameAs(member);
    }

    @Test
    void requireOwner_whenNotOwner_throwsAccessDenied() {
        Board board = new Board();
        board.setOwnerId("owner-1");

        assertThatThrownBy(() -> authorizationService.requireOwner(board, "user-2"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireOwner_whenOwner_doesNotThrow() {
        Board board = new Board();
        board.setOwnerId("owner-1");

        authorizationService.requireOwner(board, "owner-1");
    }
}
