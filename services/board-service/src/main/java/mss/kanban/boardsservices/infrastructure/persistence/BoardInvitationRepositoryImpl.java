package mss.kanban.boardsservices.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.domain.entity.BoardInvitation;
import mss.kanban.boardsservices.domain.repository.BoardInvitationRepository;
import mss.kanban.boardsservices.infrastructure.persistence.repository.SpringDataBoardInvitationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BoardInvitationRepositoryImpl implements BoardInvitationRepository {

    private final SpringDataBoardInvitationRepository delegate;
    private final BoardPersistenceMapper mapper;

    @Override
    public BoardInvitation save(BoardInvitation invitation) {
        return mapper.toDomain(delegate.save(mapper.toJpa(invitation)));
    }

    @Override
    public Optional<BoardInvitation> findById(String id) {
        return delegate.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<BoardInvitation> findByTokenHashAndStatus(String tokenHash, String status) {
        return delegate.findByTokenHashAndStatus(tokenHash, status).map(mapper::toDomain);
    }

    @Override
    public Optional<BoardInvitation> findByTokenHash(String tokenHash) {
        return delegate.findByTokenHash(tokenHash).map(mapper::toDomain);
    }


    @Override
    public List<BoardInvitation> findAllByBoardIdAndStatus(String boardId, String status) {
        return delegate.findAllByBoardIdAndStatus(boardId, status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByBoardIdAndEmailIgnoreCaseAndStatus(String boardId, String email, String status) {
        return delegate.existsByBoardIdAndEmailIgnoreCaseAndStatus(boardId, email, status);
    }

    @Override
    public void delete(BoardInvitation invitation) {
        delegate.delete(mapper.toJpa(invitation));
    }
}
