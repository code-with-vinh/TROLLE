package mss.kanban.usersservice.api.dto;

import java.util.List;

public record TwoFactorRecoveryCodesResponse(
        List<String> recoveryCodes
) {
}
