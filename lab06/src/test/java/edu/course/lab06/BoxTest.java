package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void worksWithString() {
        Box<String> stringBox = new Box<>("dataset-v1");
        assertEquals("dataset-v1", stringBox.get());

        stringBox.set("dataset-v2");
        assertEquals("dataset-v2", stringBox.get());

        // Некомпилируемая строка (ошибка типов на этапе компиляции):
        // Box<String> invalidBox = new Box<>(42);
        // stringBox.set(123);
    }

    @Test
    void worksWithInteger() {
        Box<Integer> intBox = new Box<>(128);
        assertEquals(128, intBox.get());

        intBox.set(256);
        assertEquals(256, intBox.get());
    }
}
