package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        validateSamples(samples);
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> getSortedNormalizedLabels(List<DataSample> samples) {
        validateSamples(samples);
        return samples.stream()
                .map(sample -> sample.getLabel().trim().toLowerCase(Locale.ROOT))
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<DataSample> samples) {
        validateSamples(samples);
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource, Collectors.counting()));
    }

    public Optional<DataSample> findMaxByFeatureCount(List<DataSample> samples) {
        validateSamples(samples);
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId));
    }

    public List<DataSample> sortByFeatureCountAndLabel(List<DataSample> samples) {
        validateSamples(samples);
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getLabel))
                .toList();
    }

    private void validateSamples(List<DataSample> samples) {
        if (samples == null || samples.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Samples list and its elements cannot be null");
        }
    }
}