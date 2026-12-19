package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPreparationTest {

    @Test
    void transformsAndSortsStringsWithoutMutatingOriginalList() {
        List<String> mutableInput = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> originalCopy = List.copyOf(mutableInput);

        List<String> result = mutableInput.stream()
                .filter(str -> !str.isEmpty())
                .map(str -> str.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(originalCopy, mutableInput);
    }
}
