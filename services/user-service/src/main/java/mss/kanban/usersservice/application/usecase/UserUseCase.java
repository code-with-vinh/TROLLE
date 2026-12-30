package mss.kanban.usersservice.application.usecase;

import mss.kanban.usersservice.application.command.BatchUsersQuery;
import mss.kanban.usersservice.application.command.ChangeEmailCommand;
import mss.kanban.usersservice.application.command.ChangePasswordCommand;
import mss.kanban.usersservice.application.command.UpdateProfileCommand;
import mss.kanban.usersservice.application.dto.PublicUserResult;
import mss.kanban.usersservice.application.dto.UserResult;
import mss.kanban.usersservice.domain.repository.UserSearchView;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserUseCase {

    UserResult getCurrentUser(String userId);

    List<UserSearchView> searchUsersForInvite(String requesterUserId, String query);

    UserResult updateProfile(String userId, UpdateProfileCommand command);

    UserResult completeOnboarding(String userId);

    UserResult uploadAvatar(String userId, MultipartFile file);

    void changePassword(String userId, ChangePasswordCommand command);

    String requestEmailChange(String currentUserId, ChangeEmailCommand command);

    String deactivateCurrentUser(String currentUserId);

    PublicUserResult getPublicProfile(String userId);

    List<PublicUserResult> getUsersBatch(BatchUsersQuery query);

    PublicUserResult getUserByEmail(String email);
}
