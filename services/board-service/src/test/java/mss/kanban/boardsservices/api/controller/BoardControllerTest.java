package mss.kanban.boardsservices.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mss.kanban.boardsservices.api.dto.BoardMapper;
import mss.kanban.boardsservices.api.dto.BoardResponse;
import mss.kanban.boardsservices.api.dto.CreateBoardRequest;
import mss.kanban.boardsservices.application.usecase.BoardUseCase;
import mss.kanban.boardsservices.application.dto.BoardResult;
import mss.kanban.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BoardController.class)
@Import(GlobalExceptionHandler.class)
class BoardControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    BoardUseCase boardUseCase;
    @MockitoBean
    BoardMapper boardMapper;
    @MockitoBean
    JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void createBoard_returns201AndMapsRequest() throws Exception {
        CreateBoardRequest request = new CreateBoardRequest(
                "Engineering Board", null, "PRIVATE", null, null, List.of("To Do", "Done"));
        BoardResponse domainResponse = new BoardResponse(
                "board-1", "Engineering Board", null, "ABCD", "PRIVATE", "user-1",
                null, null, null, false, null, null, false, null, null);
        BoardResult domainResult = mock(BoardResult.class);
        when(boardMapper.toCommand(any(CreateBoardRequest.class))).thenReturn(null);
        when(boardUseCase.createBoard(eq("user-1"), eq(null))).thenReturn(domainResult);
        when(boardMapper.toResponse(any(BoardResult.class))).thenReturn(domainResponse);

        mvc.perform(post("/api/v1/boards")
                        .header("X-User-Id", "user-1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("board-1"));

        verify(boardUseCase).createBoard(eq("user-1"), eq(null));
    }

    @Test
    void createBoard_invalidBody_returns400() throws Exception {
        mvc.perform(post("/api/v1/boards")
                        .header("X-User-Id", "user-1")
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBoard_missingUserHeader_returns400() throws Exception {
        mvc.perform(post("/api/v1/boards")
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"Board\"}"))
                .andExpect(status().isBadRequest());
    }
}
