package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.event.task.TaskMentionedEvent;
import mss.kanban.tasksservice.application.port.in.CommentUseCase;
import mss.kanban.tasksservice.application.port.out.TaskEventPublisherPort;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskActivityLogger;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.Comment;
import mss.kanban.tasksservice.domain.repository.CommentRepository;
import mss.kanban.tasksservice.dto.request.CreateCommentRequest;
import mss.kanban.tasksservice.dto.request.MentionRequest;
import mss.kanban.tasksservice.dto.request.UpdateCommentRequest;
import mss.kanban.tasksservice.dto.response.CommentResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentUseCaseService implements CommentUseCase {

    private final CommentRepository commentRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskActivityLogger activityLogger;
    private final TaskMapper mapper;
    private final TaskEventPublisherPort taskEventPublisher;

    @Override
    @Transactional
    public CommentResponse createComment(String taskId, CreateCommentRequest request, String actorId) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        if (request.parentId() != null) {
            findActiveComment(taskId, request.parentId());
        }
        String authorName = TaskTextUtils.defaultText(request.authorName(), actorId);
        Comment comment = new Comment();
        comment.setTaskId(taskId);
        comment.setParentId(TaskTextUtils.trimToNull(request.parentId()));
        comment.setAuthorId(actorId);
        comment.setAuthorName(authorName);
        comment.setAuthorAvatar(TaskTextUtils.trimToNull(request.authorAvatar()));
        comment.setContent(TaskTextUtils.requireText(request.content(), "Comment content is required."));
        Comment saved = commentRepository.save(comment);
        activityLogger.log(task, actorId, authorName, "COMMENT_CREATED", null, Map.of("commentId", saved.getId()));
        publishMentions(task, saved, request.mentions(), actorId, authorName);
        return mapper.toCommentResponse(saved, List.of());
    }

    @Override
    public List<CommentResponse> getComments(String taskId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        List<Comment> comments = commentRepository.findByTaskIdAndDeletedAtIsNullOrderByCreatedAtAsc(taskId);
        Map<String, List<Comment>> byParent = comments.stream()
                .filter(comment -> comment.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId));
        return comments.stream()
                .filter(comment -> comment.getParentId() == null)
                .map(comment -> buildCommentTree(comment, byParent))
                .toList();
    }

    @Override
    @Transactional
    public CommentResponse updateComment(String taskId, String commentId, UpdateCommentRequest request, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        Comment comment = findActiveComment(taskId, commentId);
        ensureAuthor(comment, actorId);
        comment.setContent(TaskTextUtils.requireText(request.content(), "Comment content is required."));
        comment.setEdited(true);
        return mapper.toCommentResponse(commentRepository.save(comment), List.of());
    }

    @Override
    @Transactional
    public void deleteComment(String taskId, String commentId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        Comment comment = findActiveComment(taskId, commentId);
        ensureAuthor(comment, actorId);
        comment.setDeletedAt(OffsetDateTime.now());
        commentRepository.save(comment);
    }

    private Comment findActiveComment(String taskId, String commentId) {
        return commentRepository.findByIdAndTaskIdAndDeletedAtIsNull(commentId, taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));
    }

    private void ensureAuthor(Comment comment, String actorId) {
        if (!Objects.equals(comment.getAuthorId(), actorId)) {
            throw new AccessDeniedException("Only the comment author can modify this comment.");
        }
    }

    private CommentResponse buildCommentTree(Comment comment, Map<String, List<Comment>> byParent) {
        List<CommentResponse> replies = byParent.getOrDefault(comment.getId(), List.of()).stream()
                .sorted(Comparator.comparing(Comment::getCreatedAt))
                .map(reply -> buildCommentTree(reply, byParent))
                .toList();
        return mapper.toCommentResponse(comment, replies);
    }

    private void publishMentions(Task task, Comment comment, List<MentionRequest> mentions, String actorId, String actorName) {
        if (mentions == null) {
            return;
        }
        mentions.stream()
                .filter(mention -> StringUtils.hasText(mention.userId()))
                .forEach(mention -> taskEventPublisher.publishTaskMentioned(TaskMentionedEvent.builder()
                        .taskId(task.getId())
                        .taskTitle(task.getTitle())
                        .boardId(task.getBoardId())
                        .commentId(comment.getId())
                        .commentContent(comment.getContent())
                        .mentionedUserId(mention.userId())
                        .mentionedUserName(mention.userName())
                        .mentionedByUserId(actorId)
                        .mentionedByUserName(actorName)
                        .occurredAt(LocalDateTime.now())
                        .build()));
    }
}
