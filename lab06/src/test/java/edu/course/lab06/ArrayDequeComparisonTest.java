
package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;

import static org.junit.jupiter.api.Assertions.*;

class ArrayDequeComparisonTest {

    @Test
    void sameLifoOrderAsArrayDeque() {
        Stack<Integer> custom = new Stack<>();

        ArrayDeque<Integer> standard =
                new ArrayDeque<>();

        int[] values = {10, 20, 30, 40};

        for (int value : values) {
            custom.push(value);
            standard.push(value);
        }

        while (!standard.isEmpty()) {
            assertEquals(
                standard.pop(),
                custom.pop()
            );
        }

        assertTrue(custom.isEmpty());
        assertEquals(0, custom.size());
    }
}
