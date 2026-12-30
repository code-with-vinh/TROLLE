package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateCommentRequest;
import mss.kanban.tasksservice.dto.request.UpdateCommentRequest;
import mss.kanban.tasksservice.dto.response.CommentResponse;

import java.util.List;

public interface CommentUseCase {
    CommentResponse createComment(String taskId, CreateCommentRequest request, String actorId);
    List<CommentResponse> getComments(String taskId, String actorId);
    CommentResponse updateComment(String taskId, String commentId, UpdateCommentRequest request, String actorId);
    void deleteComment(String taskId, String commentId, String actorId);
}
