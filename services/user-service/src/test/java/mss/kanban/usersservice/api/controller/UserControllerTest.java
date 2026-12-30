package mss.kanban.usersservice.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mss.kanban.common.exception.GlobalExceptionHandler;
import mss.kanban.usersservice.api.dto.ChangePasswordRequest;
import mss.kanban.usersservice.api.dto.UserMapper;
import mss.kanban.usersservice.api.dto.UserProfileResponse;
import mss.kanban.usersservice.api.dto.UserResponse;
import mss.kanban.usersservice.application.command.ChangePasswordCommand;
import mss.kanban.usersservice.application.dto.UserResult;
import mss.kanban.usersservice.application.usecase.UserUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    UserUseCase userUseCase;
    @MockitoBean
    UserMapper userMapper;
    @MockitoBean
    JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void getCurrentUser_returns200WithProfile() throws Exception {
        UserResult result = new UserResult(
                "user-1", "user@example.com", "MEMBER", true, true,
                null, null, OffsetDateTime.now(), OffsetDateTime.now(), null);
        UserResponse response = new UserResponse(
                "user-1", "user@example.com", "MEMBER", true, true,
                null, null, null, null, (UserProfileResponse) null);
        when(userUseCase.getCurrentUser("user-1")).thenReturn(result);
        when(userMapper.toResponse(result)).thenReturn(response);

        mvc.perform(get("/api/v1/users/me").header("X-User-Id", "user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("user-1"))
                .andExpect(jsonPath("$.data.emailVerified").value(true));
    }

    @Test
    void changePassword_validRequest_forwardsCommand() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("old-pass", "new-pass");
        ChangePasswordCommand command = new ChangePasswordCommand("old-pass", "new-pass");
        when(userMapper.toCommand(request)).thenReturn(command);

        mvc.perform(put("/api/v1/users/me/password")
                        .header("X-User-Id", "user-1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(userUseCase).changePassword(eq("user-1"), eq(command));
    }

    @Test
    void changePassword_invalidRequest_returns400() throws Exception {
        mvc.perform(put("/api/v1/users/me/password")
                        .header("X-User-Id", "user-1")
                        .contentType(APPLICATION_JSON)
                        .content("{\"oldPassword\":\"\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCurrentUser_missingUserHeader_returns400() throws Exception {
        mvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isBadRequest());
    }
}
