package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DatasetAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        validateList(samples);
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            SampleStatus status = sample.getStatus();
            Integer current = counts.get(status);
            counts.put(status, current == null ? 1 : current + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<DataSample> samples) {
        validateList(samples);
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<DataSample> sortByFeatureCountAndId(List<DataSample> samples) {
        validateList(samples);
        List<DataSample> sorted = new ArrayList<>(samples);
        sorted.sort(
                Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId)
        );
        return sorted;
    }

    private void validateList(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list cannot be null");
        }
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("Sample element cannot be null");
            }
        }
    }
}
