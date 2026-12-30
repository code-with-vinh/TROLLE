package mss.kanban.usersservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.dto.ApiResponse;
import mss.kanban.usersservice.application.usecase.UserUseCase;
import mss.kanban.usersservice.api.dto.BatchUsersRequest;
import mss.kanban.usersservice.api.dto.InternalUserResponse;
import mss.kanban.usersservice.api.dto.UserMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserUseCase userUseCase;
    private final UserMapper userMapper;

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<List<InternalUserResponse>>> getUsersBatch(
            @Valid @RequestBody BatchUsersRequest request) {
        List<InternalUserResponse> users = userUseCase.getUsersBatch(userMapper.toQuery(request)).stream()
                .map(userMapper::toInternalResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse<InternalUserResponse>> getUserByEmail(
            @RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(
                userMapper.toInternalResponse(userUseCase.getUserByEmail(email))));
    }
}
