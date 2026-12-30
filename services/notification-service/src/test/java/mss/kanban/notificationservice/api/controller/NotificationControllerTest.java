package mss.kanban.notificationservice.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mss.kanban.common.exception.AccessDeniedException;
import mss.kanban.common.exception.GlobalExceptionHandler;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.notificationservice.api.dto.NotificationResponse;
import mss.kanban.notificationservice.api.dto.PageResponse;
import mss.kanban.notificationservice.api.dto.UpdatePreferencesRequest;
import mss.kanban.notificationservice.application.usecase.NotificationPreferenceUseCase;
import mss.kanban.notificationservice.application.usecase.NotificationUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice test cho REST layer N-01..N-08 — không cần DB/RabbitMQ. */
@WebMvcTest(NotificationController.class)
@Import(GlobalExceptionHandler.class)
class NotificationControllerTest {

    private static final String UID = "u1";

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    NotificationUseCase notificationUseCase;
    @MockitoBean
    NotificationPreferenceUseCase notificationPreferenceUseCase;

    // App class @Import(JpaAuditingConfig) bật JPA auditing → @WebMvcTest đòi metamodel.
    // Cấp mock để context web slice load được mà không cần JPA thật.
    @MockitoBean
    JpaMetamodelMappingContext jpaMetamodelMappingContext;

    private NotificationResponse sample() {
        return new NotificationResponse(
                "n1", "TASK_ASSIGNED", "Title", "msg",
                new NotificationResponse.Actor("u2", "An"),
                new NotificationResponse.Reference("TASK", "t1", "b1"),
                null, false, null, false, null, null);
    }

    @Test
    void list_returns200WithEnvelope() throws Exception {
        when(notificationUseCase.listForRecipient(eq(UID), isNull(), isNull(), isNull(), eq(0), eq(20)))
                .thenReturn(new PageResponse<>(List.of(sample()), 0, 20, 1, 1));

        mvc.perform(get("/api/v1/notifications").header("X-User-Id", UID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].isRead").value(false))
                .andExpect(jsonPath("$.data.content[0].actor.name").value("An"));
    }

    @Test
    void list_passesBoardIdAndTypeFilters() throws Exception {
        when(notificationUseCase.listForRecipient(eq(UID), eq(false), eq("b1"), eq("TASK_ASSIGNED"), eq(0), eq(20)))
                .thenReturn(new PageResponse<>(List.of(sample()), 0, 20, 1, 1));

        mvc.perform(get("/api/v1/notifications")
                        .header("X-User-Id", UID)
                        .param("isRead", "false")
                        .param("boardId", "b1")
                        .param("type", "TASK_ASSIGNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void unreadCount_returnsCount() throws Exception {
        when(notificationUseCase.unreadCount(UID)).thenReturn(3L);

        mvc.perform(get("/api/v1/notifications/unread-count").header("X-User-Id", UID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(3));
    }

    @Test
    void markRead_returns200() throws Exception {
        when(notificationUseCase.markRead("n1", UID)).thenReturn(sample());

        mvc.perform(patch("/api/v1/notifications/n1/read").header("X-User-Id", UID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("n1"));
    }

    @Test
    void markRead_notFound_maps404() throws Exception {
        when(notificationUseCase.markRead("x", UID))
                .thenThrow(new ResourceNotFoundException("Notification", "x"));

        mvc.perform(patch("/api/v1/notifications/x/read").header("X-User-Id", UID))
                .andExpect(status().isNotFound());
    }

    @Test
    void markRead_otherOwner_maps403() throws Exception {
        when(notificationUseCase.markRead("n1", UID))
                .thenThrow(new AccessDeniedException("not yours"));

        mvc.perform(patch("/api/v1/notifications/n1/read").header("X-User-Id", UID))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_returns200() throws Exception {
        mvc.perform(delete("/api/v1/notifications/n1").header("X-User-Id", UID))
                .andExpect(status().isOk());
    }

    @Test
    void updatePreferences_invalidBody_returns400() throws Exception {
        // preferences rỗng vi phạm @NotEmpty
        UpdatePreferencesRequest bad = new UpdatePreferencesRequest(List.of());

        mvc.perform(put("/api/v1/notifications/preferences")
                        .header("X-User-Id", UID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }
}
