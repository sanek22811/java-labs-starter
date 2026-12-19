package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private List<DataSample> createDataset() {
        return List.of(
                new DataSample("S-1", "  Cat ", "camera-1", 128, SampleStatus.READY),
                new DataSample("S-2", "dog", "lidar-1", 64, SampleStatus.RAW),
                new DataSample("S-3", "Bird", "camera-1", 64, SampleStatus.READY),
                new DataSample("S-4", "CAT", "radar-2", 256, SampleStatus.REJECTED)
        );
    }

    @Test
    void handlesEmptyListAcrossAllOperations() {
        List<DataSample> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(analytics.getSortedNormalizedLabels(empty).isEmpty());
        assertTrue(analytics.countBySource(empty).isEmpty());
        assertTrue(analytics.findMaxByFeatureCount(empty).isEmpty());
        assertTrue(analytics.sortByFeatureCountAndLabel(empty).isEmpty());
    }

    @Test
    void handlesSingleElementList() {
        DataSample single = new DataSample("S-10", "Car", "camera-A", 32, SampleStatus.PREPROCESSED);
        List<DataSample> list = List.of(single);

        assertEquals(List.of(single), analytics.filterByStatus(list, SampleStatus.PREPROCESSED));
        assertTrue(analytics.filterByStatus(list, SampleStatus.READY).isEmpty());
        assertEquals(List.of("car"), analytics.getSortedNormalizedLabels(list));
        assertEquals(Map.of("camera-A", 1L), analytics.countBySource(list));

        Optional<DataSample> max = analytics.findMaxByFeatureCount(list);
        assertTrue(max.isPresent());
        assertEquals(single, max.orElseThrow());

        assertEquals(List.of(single), analytics.sortByFeatureCountAndLabel(list));
    }

    @Test
    void filtersByStatusAndGroupsBySourceForMultipleGroups() {
        List<DataSample> dataset = createDataset();

        List<DataSample> readySamples = analytics.filterByStatus(dataset, SampleStatus.READY);
        assertEquals(2, readySamples.size());
        assertEquals(List.of("S-1", "S-3"), readySamples.stream().map(DataSample::getId).toList());

        List<String> normalizedLabels = analytics.getSortedNormalizedLabels(dataset);
        assertEquals(List.of("bird", "cat", "dog"), normalizedLabels);

        Map<String, Long> sourceCounts = analytics.countBySource(dataset);
        assertEquals(Map.of(
                "camera-1", 2L,
                "lidar-1", 1L,
                "radar-2", 1L
        ), sourceCounts);
    }

    @Test
    void sortsByFeatureCountAndBreaksTiesByLabel() {
        List<DataSample> dataset = createDataset();

        List<DataSample> sorted = analytics.sortByFeatureCountAndLabel(dataset);

        assertEquals(List.of("S-3", "S-2", "S-1", "S-4"),
                sorted.stream().map(DataSample::getId).toList());
    }

    @Test
    void findsMaxFeatureCountAndHandlesEmptyOptional() {
        List<DataSample> dataset = createDataset();

        Optional<DataSample> maxPresent = analytics.findMaxByFeatureCount(dataset);
        assertTrue(maxPresent.isPresent());
        assertEquals("S-4", maxPresent.orElseThrow().getId());

        Optional<DataSample> maxAbsent = analytics.findMaxByFeatureCount(List.of());
        assertTrue(maxAbsent.isEmpty());
    }

    @Test
    void doesNotMutateInputList() {
        List<DataSample> mutableInput = new ArrayList<>(createDataset());
        List<DataSample> snapshot = List.copyOf(mutableInput);

        analytics.filterByStatus(mutableInput, SampleStatus.READY);
        analytics.getSortedNormalizedLabels(mutableInput);
        analytics.countBySource(mutableInput);
        analytics.findMaxByFeatureCount(mutableInput);
        analytics.sortByFeatureCountAndLabel(mutableInput);

        assertEquals(snapshot, mutableInput);
    }

    @Test
    void rejectsNullArguments() {
        List<DataSample> validList = createDataset();

        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(null, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(validList, null));
        assertThrows(IllegalArgumentException.class, () -> analytics.getSortedNormalizedLabels(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.countBySource(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.findMaxByFeatureCount(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndLabel(null));
    }
}