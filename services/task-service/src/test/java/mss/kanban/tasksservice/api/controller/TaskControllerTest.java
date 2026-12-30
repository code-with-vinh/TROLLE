package mss.kanban.tasksservice.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mss.kanban.common.exception.GlobalExceptionHandler;
import mss.kanban.tasksservice.application.port.in.ActivityQueryUseCase;
import mss.kanban.tasksservice.application.port.in.AnalyticsUseCase;
import mss.kanban.tasksservice.application.port.in.AttachmentUseCase;
import mss.kanban.tasksservice.application.port.in.ChecklistUseCase;
import mss.kanban.tasksservice.application.port.in.CommentUseCase;
import mss.kanban.tasksservice.application.port.in.LabelUseCase;
import mss.kanban.tasksservice.application.port.in.TaskCrudUseCase;
import mss.kanban.tasksservice.application.port.in.WatcherUseCase;
import mss.kanban.tasksservice.dto.request.CreateTaskRequest;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    TaskCrudUseCase taskCrudUseCase;
    @MockitoBean
    LabelUseCase labelUseCase;
    @MockitoBean
    CommentUseCase commentUseCase;
    @MockitoBean
    AttachmentUseCase attachmentUseCase;
    @MockitoBean
    ChecklistUseCase checklistUseCase;
    @MockitoBean
    WatcherUseCase watcherUseCase;
    @MockitoBean
    ActivityQueryUseCase activityQueryUseCase;
    @MockitoBean
    AnalyticsUseCase analyticsUseCase;

    @MockitoBean
    JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void createTask_returns201AndForwardsAuthenticatedUser() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
                "board-1", "column-1", "Implement tests", null, null,
                null, null, null, null, null, null, false, null);
        TaskResponse response = new TaskResponse(
                "task-1", "board-1", "column-1", "Implement tests", null, "1",
                "NONE", null, null, null, null, null, "user-1", null,
                false, null, null, null, null, List.<LabelResponse>of(), 0, 0, 0);
        when(taskCrudUseCase.createTask(eq(request), eq("user-1"), eq("Tester"))).thenReturn(response);

        mvc.perform(post("/api/v1/tasks")
                        .header("X-User-Id", "user-1")
                        .header("X-User-Name", "Tester")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("task-1"));

        verify(taskCrudUseCase).createTask(eq(request), eq("user-1"), eq("Tester"));
    }

    @Test
    void createTask_invalidBody_returns400AndDoesNotCallUseCase() throws Exception {
        mvc.perform(post("/api/v1/tasks")
                        .header("X-User-Id", "user-1")
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTask_missingUserHeader_returns400() throws Exception {
        mvc.perform(post("/api/v1/tasks")
                        .contentType(APPLICATION_JSON)
                        .content("{\"boardId\":\"b\",\"columnId\":\"c\",\"title\":\"t\"}"))
                .andExpect(status().isBadRequest());
    }
}
