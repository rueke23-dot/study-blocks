package study;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class StudyPlanTest {

    // available,duration,pause -> blocks,remaining
    @ParameterizedTest(name = "[{index}] {0} мин, блок {1}, перерыв {2} -> blocks={3}, remaining={4}")
    @CsvSource({
        "0, 25, 5, 0, 0",
        "24, 25, 5, 0, 24",
        "25, 25, 5, 1, 0",
        "54, 25, 5, 1, 29",
        "55, 25, 5, 2, 0",
        "50, 25, 0, 2, 0",
        "2147483647, 1, 1, 1073741824, 0",
    })
    void calculatesMaximalBlocks(int available, int duration, int pause, int expectedBlocks, int expectedRemaining) {
        StudyPlan plan = StudyPlan.calculate(available, duration, pause);
        assertEquals(expectedBlocks, plan.blocks(), "blocks");
        assertEquals(expectedRemaining, plan.remainingMinutes(), "remainingMinutes");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, Integer.MIN_VALUE})
    void rejectsNegativeAvailable(int available) {
        assertThrows(IllegalArgumentException.class, () -> StudyPlan.calculate(available, 25, 5));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void rejectsNonPositiveDuration(int duration) {
        assertThrows(IllegalArgumentException.class, () -> StudyPlan.calculate(55, duration, 5));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, Integer.MIN_VALUE})
    void rejectsNegativePause(int pause) {
        assertThrows(IllegalArgumentException.class, () -> StudyPlan.calculate(55, 25, pause));
    }
}
