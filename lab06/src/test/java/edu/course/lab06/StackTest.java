package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
    }

    @Test
    void pushPeekAndPopFollowLifoWithStrings() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());

        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals(1, stack.size());
        assertEquals("first", stack.peek());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithDataSamples() {
        Stack<DataSample> sampleStack = new Stack<>();
        DataSample s1 = new DataSample("S-1", "cat", "camera-1", 64, SampleStatus.RAW);
        DataSample s2 = new DataSample("S-2", "dog", "camera-2", 128, SampleStatus.READY);

        sampleStack.push(s1);
        sampleStack.push(s2);

        assertEquals(s2, sampleStack.peek());
        assertEquals(s2, sampleStack.pop());
        assertEquals(s1, sampleStack.pop());
    }

    @Test
    void rejectsNullValue() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }
}