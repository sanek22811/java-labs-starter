package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatasetAnalyticsTest {

    private final DatasetAnalytics analytics = new DatasetAnalytics();

    private List<DataSample> sampleDataset() {
        return List.of(
                new DataSample("S-3", "cat", "camera-A", 128, SampleStatus.READY),
                new DataSample("S-1", "dog", "lidar-1", 64, SampleStatus.RAW),
                new DataSample("S-2", "bird", "camera-A", 64, SampleStatus.READY),
                new DataSample("S-4", "car", "radar-2", 256, SampleStatus.REJECTED)
        );
    }

    @Test
    void countsSamplesByStatus() {
        Map<SampleStatus, Integer> counts = analytics.countByStatus(sampleDataset());

        assertEquals(3, counts.size());
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.RAW));
        assertEquals(1, counts.get(SampleStatus.REJECTED));
    }

    @Test
    void extractsUniqueSourcesPreservingOrder() {
        Set<String> sources = analytics.uniqueSources(sampleDataset());

        assertEquals(List.of("camera-A", "lidar-1", "radar-2"), List.copyOf(sources));
    }

    @Test
    void sortsByFeatureCountThenIdWithoutMutatingInput() {
        List<DataSample> original = sampleDataset();
        List<DataSample> snapshot = List.copyOf(original);

        List<DataSample> sorted = analytics.sortByFeatureCountAndId(original);

        assertEquals(snapshot, original);
        assertEquals(List.of("S-1", "S-2", "S-3", "S-4"),
                List.of(sorted.get(0).getId(), sorted.get(1).getId(), sorted.get(2).getId(), sorted.get(3).getId()));
    }

    @Test
    void rejectsNullInput() {
        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.uniqueSources(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndId(null));
    }
}