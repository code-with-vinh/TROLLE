package mss.kanban.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import mss.kanban.common.dto.ApiResponse;

class CommonWebTests {

    @Test
    void apiResponseSuccessBuildsCorrectly() {
        ApiResponse<String> response = ApiResponse.success("test data");
        assertNotNull(response);
        assertNotNull(response.getTimestamp());
    }
}
