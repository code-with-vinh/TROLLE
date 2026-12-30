package mss.kanban.tasksservice.application.usecase;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaskPositionsTest {

    @Test
    void encodedPositionsSortAsStringsInNumericOrder() {
        // Day chinh la tinh chat bi vi pham truoc day: base36 do dai thay doi khien
        // "1jk" (2000) dung truoc "rs" (1000) khi ORDER BY tren kieu chuoi.
        List<Long> ranks = new ArrayList<>();
        for (long rank = TaskPositions.STEP; rank <= 60_000L; rank += TaskPositions.STEP) {
            ranks.add(rank);
        }

        List<String> encoded = ranks.stream().map(TaskPositions::encode).toList();
        List<String> sorted = encoded.stream().sorted(Comparator.naturalOrder()).toList();

        assertThat(sorted).containsExactlyElementsOf(encoded);
    }

    @Test
    void encodeMatchesTheColumnPositionFormat() {
        assertThat(TaskPositions.encode(1000L)).matches("^[0-2]\\|[0-9a-z]+:$");
        assertThat(TaskPositions.encode(1000L)).isEqualTo("0|00000rs:");
    }

    @Test
    void decodeIsInverseOfEncode() {
        for (long rank : new long[] {1L, 1000L, 2000L, 78_364L, 9_999_999L}) {
            assertThat(TaskPositions.decode(TaskPositions.encode(rank))).isEqualTo(rank);
        }
    }

    @Test
    void midpointReturnsValueStrictlyBetweenBounds() {
        long mid = TaskPositions.midpoint(1000L, 2000L);

        assertThat(mid).isGreaterThan(1000L).isLessThan(2000L);
    }

    @Test
    void midpointSignalsWhenNoGapIsLeft() {
        assertThat(TaskPositions.midpoint(1000L, 1001L)).isEqualTo(-1L);
        assertThat(TaskPositions.midpoint(1000L, 1000L)).isEqualTo(-1L);
    }
}
