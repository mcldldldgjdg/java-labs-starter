
package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class BoxTest {

    @Test
    void worksWithStrings() {
        Box<String> box = new Box<>("Java");

        assertEquals("Java", box.get());

        box.set("Maven");

        assertEquals("Maven", box.get());

        // Ошибка компиляции:
        // box.set(123);
    }

    @Test
    void worksWithIntegers() {
        Box<Integer> box = new Box<>(10);

        assertEquals(Integer.valueOf(10), box.get());

        box.set(25);

        assertEquals(Integer.valueOf(25), box.get());

        // Ошибка компиляции:
        // box.set("Текст");
    }
}
