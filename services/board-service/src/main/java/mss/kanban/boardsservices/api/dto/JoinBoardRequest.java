package mss.kanban.boardsservices.api.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinBoardRequest(@NotBlank String boardCode) {
}
