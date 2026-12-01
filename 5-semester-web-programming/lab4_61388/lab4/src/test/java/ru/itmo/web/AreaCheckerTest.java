package ru.itmo.web;

import org.junit.jupiter.api.Test;
import ru.itmo.web.service.AreaChecker;

import static org.junit.jupiter.api.Assertions.*;

class AreaCheckerTest {
    private final AreaChecker checker = new AreaChecker();

    @Test
    void checksAllFiguresAndTheirBoundaries() {
        for (double r : new double[]{1, 1.5, 2, 2.5, 3}) {
            assertTrue(checker.check(0, 0, r));
            assertTrue(checker.check(r, r, r));
            assertTrue(checker.check(r * 0.75, r * 0.75, r));
            assertFalse(checker.check(r + 0.001, r, r));
            assertFalse(checker.check(r, r + 0.001, r));
            assertTrue(checker.check(-r, 0, r));
            assertTrue(checker.check(0, -r, r));
            assertTrue(checker.check(-0.6 * r, -0.8 * r + 1e-10, r));
            assertFalse(checker.check(-0.8 * r, -0.8 * r, r));
            assertTrue(checker.check(r / 2, 0, r));
            assertTrue(checker.check(r / 4, -r / 4, r));
            assertFalse(checker.check(r / 4, -r / 4 - 0.001, r));
            assertFalse(checker.check(-0.1, 0.1, r));
        }
    }
}
