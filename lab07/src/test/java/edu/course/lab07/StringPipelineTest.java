package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StringPipelineTest {
    @Test
    void requiredExampleAndOriginalListUnchanged() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> before = new ArrayList<>(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"),
                StringPipeline.normalizeAndSort(input));
        assertEquals(before, input);
    }

    @Test
    void emptyListProducesEmptyResult() {
        assertEquals(List.of(), StringPipeline.normalizeAndSort(new ArrayList<>()));
    }

    @Test
    void equalLengthStringsSortedAlphabetically() {
        assertEquals(List.of("ANT", "CAT", "DOG"),
                StringPipeline.normalizeAndSort(List.of("dog", "ant", "cat")));
    }

    @Test
    void rejectsNullListAndNullElement() {
        assertThrows(NullPointerException.class,
                () -> StringPipeline.normalizeAndSort(null));
        List<String> withNull = new ArrayList<>();
        withNull.add("java");
        withNull.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> StringPipeline.normalizeAndSort(withNull));
    }
}
