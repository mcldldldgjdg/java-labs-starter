
package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<Integer> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void followsLifoOrder() {
        Stack<Integer> stack = new Stack<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(Integer.valueOf(30), stack.pop());
        assertEquals(Integer.valueOf(20), stack.pop());
        assertEquals(Integer.valueOf(10), stack.pop());

        assertTrue(stack.isEmpty());
    }

    @Test
    void peekDoesNotRemoveElement() {
        Stack<String> stack = new Stack<>();

        stack.push("Java");
        stack.push("Maven");

        assertEquals("Maven", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("Maven", stack.peek());
    }

    @Test
    void emptyStackThrowsException() {
        Stack<Integer> stack = new Stack<>();

        assertThrows(
            NoSuchElementException.class,
            stack::pop
        );

        assertThrows(
            NoSuchElementException.class,
            stack::peek
        );
    }

    @Test
    void rejectsNull() {
        Stack<String> stack = new Stack<>();

        assertThrows(
            NullPointerException.class,
            () -> stack.push(null)
        );
    }

    @Test
    void supportsDifferentTypes() {
        Stack<String> strings = new Stack<>();
        Stack<Integer> integers = new Stack<>();

        strings.push("Hello");
        integers.push(42);

        assertEquals("Hello", strings.pop());
        assertEquals(
            Integer.valueOf(42),
            integers.pop()
        );
    }
}
