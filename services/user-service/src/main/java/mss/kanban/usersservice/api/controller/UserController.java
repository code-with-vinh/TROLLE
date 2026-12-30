package mss.kanban.usersservice.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.usersservice.application.usecase.UserUseCase;
import mss.kanban.usersservice.api.dto.ChangePasswordRequest;
import mss.kanban.usersservice.api.dto.UpdateUserProfileRequest;
import mss.kanban.usersservice.api.dto.UserMapper;
import mss.kanban.usersservice.api.dto.UserSearchResponse;
import mss.kanban.usersservice.api.dto.UserResponse;
import mss.kanban.usersservice.api.dto.ChangeEmailRequest;
import mss.kanban.usersservice.api.dto.AuthMessageResponse;
import mss.kanban.usersservice.api.dto.PublicUserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and invite search APIs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserUseCase userUseCase;
    private final UserMapper userMapper;

    @PutMapping("/me/email")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> changeEmail(
            @RequestHeader("X-User-Id") String currentUserId,
            @Valid @RequestBody ChangeEmailRequest request) {
        return ResponseEntity.ok(ApiResponse.success(new AuthMessageResponse(
                userUseCase.requestEmailChange(currentUserId, userMapper.toCommand(request)))));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<AuthMessageResponse>> deactivateCurrentUser(
            @RequestHeader("X-User-Id") String currentUserId) {
        return ResponseEntity.ok(ApiResponse.success(
                new AuthMessageResponse(userUseCase.deactivateCurrentUser(currentUserId))));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<PublicUserResponse>> getPublicProfile(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(userUseCase.getPublicProfile(userId))));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Get the current authenticated user's profile.")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(userUseCase.getCurrentUser(userId))));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users for invite", description = "Requires an authenticated gateway user context. Search active users by email or display name for board invitation.")
    public ResponseEntity<ApiResponse<List<UserSearchResponse>>> searchUsers(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam("q") String query) {
        List<UserSearchResponse> results = userUseCase.searchUsersForInvite(userId, query).stream()
                .map(userMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PutMapping("/me/profile")
    @Operation(summary = "Update profile", description = "Update the current user's profile information.")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(userUseCase.updateProfile(userId, userMapper.toCommand(request)))));
    }

    @PostMapping("/me/onboarding/complete")
    @Operation(summary = "Complete onboarding", description = "Mark the current user's onboarding flow as completed.")
    public ResponseEntity<ApiResponse<UserResponse>> completeOnboarding(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(userUseCase.completeOnboarding(userId))));
    }

    @PostMapping("/me/avatar")
    @Operation(summary = "Upload avatar", description = "Upload a new avatar for the current user.")
    public ResponseEntity<ApiResponse<UserResponse>> uploadAvatar(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toResponse(userUseCase.uploadAvatar(userId, file))));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Change password", description = "Change the current user's password and revoke active sessions.")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        userUseCase.changePassword(userId, userMapper.toCommand(request));
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully.", null));
    }
}
