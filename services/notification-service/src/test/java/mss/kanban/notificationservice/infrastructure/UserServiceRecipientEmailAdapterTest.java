package mss.kanban.notificationservice.infrastructure;

import mss.kanban.common.dto.ApiResponse;
import mss.kanban.notificationservice.infrastructure.feign.BatchUsersRequest;
import mss.kanban.notificationservice.infrastructure.feign.InternalUserResponse;
import mss.kanban.notificationservice.infrastructure.feign.UserServiceClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserServiceRecipientEmailAdapterTest {

    @Test
    void resolveEmail_returnsEmailFromInternalBatchApi() {
        UserServiceClient userServiceClient = Mockito.mock(UserServiceClient.class);
        UserServiceRecipientEmailAdapter adapter = new UserServiceRecipientEmailAdapter(userServiceClient);

        InternalUserResponse mockUser = new InternalUserResponse(
                "u2", "u2@mail.com", "User Two", "User Two", null, null, null
        );
        when(userServiceClient.getUsersBatch(new BatchUsersRequest(List.of("u2"))))
                .thenReturn(ApiResponse.success(List.of(mockUser)));

        Optional<String> email = adapter.resolveEmail("u2");

        assertThat(email).contains("u2@mail.com");
    }

    @Test
    void resolveEmail_returnsEmptyWhenUserServiceFails() {
        UserServiceClient userServiceClient = Mockito.mock(UserServiceClient.class);
        UserServiceRecipientEmailAdapter adapter = new UserServiceRecipientEmailAdapter(userServiceClient);

        when(userServiceClient.getUsersBatch(any(BatchUsersRequest.class)))
                .thenReturn(ApiResponse.success(List.of()));

        assertThat(adapter.resolveEmail("missing")).isEmpty();
    }
}
