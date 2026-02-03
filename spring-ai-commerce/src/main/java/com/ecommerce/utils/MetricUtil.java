package com.ecommerce.utils;

import com.ecommerce.model.Metric;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MetricUtil {
    public static double calculateAverage(List<Metric> metrics) {
        if (metrics == null || metrics.isEmpty()) return 0.0;
        return metrics.stream()
                .mapToDouble(Metric::getValue)
                .average()
                .orElse(0.0);
    }

    public static double calculateMax(List<Metric> metrics) {
        if (metrics == null || metrics.isEmpty()) return 0.0;
        return metrics.stream()
                .mapToDouble(Metric::getValue)
                .max()
                .orElse(0.0);
    }

    public static double calculateMin(List<Metric> metrics) {
        if (metrics == null || metrics.isEmpty()) return 0.0;
        return metrics.stream()
                .mapToDouble(Metric::getValue)
                .min()
                .orElse(0.0);
    }

    public static Map<String, Double> calculateMetricsByType(List<Metric> metrics) {
        return metrics.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getType().name(),
                        Collectors.averagingDouble(Metric::getValue)
                ));
    }

    public static Map<String, Double> calculateMetricsByNode(List<Metric> metrics) {
        return metrics.stream()
                .collect(Collectors.groupingBy(
                        Metric::getNodeId,
                        Collectors.averagingDouble(Metric::getValue)
                ));
    }

    public static Map<String, Double> calculateMetricsByTimeRange(
            List<Metric> metrics, String start, String end) {
        return metrics.stream()
                .filter(m -> TimeUtil.parseDateTime(start).isBefore(m.getTimestamp()) &&
                        TimeUtil.parseDateTime(end).isAfter(m.getTimestamp()))
                .collect(Collectors.groupingBy(
                        m -> m.getMetricName(),
                        Collectors.averagingDouble(Metric::getValue)
                ));
    }

    public static double calculateMetricTrend(List<Metric> metrics) {
        if (metrics == null || metrics.size() < 2) return 0.0;
        
        double firstValue = metrics.get(0).getValue();
        double lastValue = metrics.get(metrics.size() - 1).getValue();
        
        return ((lastValue - firstValue) / firstValue) * 100;
    }

    public static boolean isMetricAnomaly(double value, double threshold) {
        return Math.abs(value) > threshold;
    }

    public static double calculateConfidenceScore(List<Metric> metrics) {
        if (metrics == null || metrics.isEmpty()) return 0.0;
        
        double avg = calculateAverage(metrics);
        double stdDev = calculateStandardDeviation(metrics, avg);
        
        return 100 - (stdDev / avg * 100);
    }

    private static double calculateStandardDeviation(List<Metric> metrics, double mean) {
        double sum = metrics.stream()
                .mapToDouble(m -> Math.pow(m.getValue() - mean, 2))
                .sum();
        return Math.sqrt(sum / metrics.size());
    }
}
