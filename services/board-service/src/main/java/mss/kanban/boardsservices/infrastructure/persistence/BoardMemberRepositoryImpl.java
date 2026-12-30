package mss.kanban.boardsservices.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.repository.BoardMemberRepository;
import mss.kanban.boardsservices.infrastructure.persistence.repository.SpringDataBoardMemberRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BoardMemberRepositoryImpl implements BoardMemberRepository {

    private final SpringDataBoardMemberRepository delegate;
    private final BoardPersistenceMapper mapper;

    @Override
    public BoardMember save(BoardMember member) {
        return mapper.toDomain(delegate.save(mapper.toJpa(member)));
    }

    @Override
    public List<BoardMember> findAllByBoardId(String boardId) {
        return delegate.findAllByBoardId(boardId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<BoardMember> findByBoardIdAndUserId(String boardId, String userId) {
        return delegate.findByBoardIdAndUserId(boardId, userId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByBoardIdAndUserId(String boardId, String userId) {
        return delegate.existsByBoardIdAndUserId(boardId, userId);
    }

    @Override
    public void deleteByBoardIdAndUserId(String boardId, String userId) {
        delegate.deleteByBoardIdAndUserId(boardId, userId);
    }

    @Override
    public long countByBoardIdAndRole(String boardId, String role) {
        return delegate.countByBoardIdAndRole(boardId, role);
    }

    @Override
    public void delete(BoardMember member) {
        delegate.delete(mapper.toJpa(member));
    }
}
