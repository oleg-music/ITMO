package ru.itmo.web;

import org.junit.jupiter.api.Test;
import ru.itmo.web.model.ResultsBean;
import ru.itmo.web.service.AreaChecker;
import ru.itmo.web.service.PointService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PointServiceTest {
    private final ResultsBean results = new ResultsBean();
    private final PointService service = new PointService(results, new AreaChecker());

    @Test
    void recordsEachSelectedXAndClearsSharedState() {
        service.checkForm(List.of("0", "5"), "1,5", "2.5");
        service.checkClick("-0.5", "-0.5", "1");
        assertEquals(3, results.getStatistics().total());
        assertEquals(2, results.getStatistics().hits());
        assertEquals(1, results.getStatistics().misses());
        results.getResults().clear();
        assertEquals(3, results.getResults().size());
        results.clear();
        assertEquals(0, results.getStatistics().total());
        assertEquals(0, results.getStatistics().hits());
        assertEquals(0, results.getStatistics().misses());
        assertNotEquals("Очистка ещё не выполнялась", results.getStatistics().lastClearedAt());
    }

    @Test
    void rejectsInvalidFormWithoutPartialSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of("0", "6"), "1", "1"));
        assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of("0.5"), "1", "1"));
        assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of("0", "0"), "1", "1"));
        assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of(), "1", "1"));
        for (String y : List.of("", "NaN", "Infinity", "-3", "3", "1abc", "1e0")) {
            assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of("0"), y, "1"));
        }
        for (String r : List.of("", "0", "1.1", "3.5", "NaN")) {
            assertThrows(IllegalArgumentException.class, () -> service.checkForm(List.of("0"), "1", r));
        }
        assertEquals(0, results.getStatistics().total());
    }

    @Test
    void allowsContinuousCanvasCoordinatesButRejectsOutsideCanvas() {
        service.checkClick("0.25", "0.25", "1.5");
        service.checkClick("5.556", "-5.556", "3");
        assertThrows(IllegalArgumentException.class, () -> service.checkClick("5.557", "0", "3"));
        assertThrows(IllegalArgumentException.class, () -> service.checkClick("NaN", "0", "3"));
        assertEquals(2, results.getStatistics().total());
    }
}
