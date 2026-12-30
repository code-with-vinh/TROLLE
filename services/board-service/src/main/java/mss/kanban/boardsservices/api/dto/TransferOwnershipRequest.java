package mss.kanban.boardsservices.api.dto;

import jakarta.validation.constraints.NotBlank;

public record TransferOwnershipRequest(@NotBlank String newOwnerId) {
}
