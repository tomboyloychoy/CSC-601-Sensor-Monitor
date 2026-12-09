package gateway;

import model.AggregateRecord;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GatewayAnalyzer (Starter Template)
 * -----------------------------------------------
 * Pure functional-style analytics used by HealthMonitor.
 *
 * You must implement each analytic operation using the
 * Java Stream API. No imperative loops allowed.
 *
 * NOTE:
 * - DO NOT mutate the snapshot.
 * - DO NOT modify the AggregateRecord instances.
 * - DO NOT perform any logging in this class.
 * (Logging is done by HealthMonitor.)
 */
public class GatewayAnalyzer {

    /**
     * Determines the sensor with the highest average reading.
     * Returns the AggregateRecord with highest average reading, or empty if no data.
     */
    public static Optional<AggregateRecord> findHighestAverageSensor(
            Collection<AggregateRecord> records) {
        if (records == null) {
            return Optional.empty();
        }
        return records.stream()
                .max(Comparator.comparingDouble((AggregateRecord record) -> record.getAverage()));
    }


    /**
     * Filters sensors which are more actively transmitting data.
     * Returns a list of sensors whose reading count >= minReadings.
     */
    public static List<AggregateRecord> getActiveSensors(
            Collection<AggregateRecord> records,
            long minReadings) {

        return records.stream()
                .filter(record -> record.getCount() >= minReadings)
                .collect(Collectors.toUnmodifiableList());
    }


    /**
     * Calculates the overall System average (simple unweighted mean of sensor averages).
     * Compute and return the average of all sensor averages.
     */
    public static double getSystemAverageReading(
            Collection<AggregateRecord> records) {
        /* TODO compute mean of all AggregateRecord.getAverage()
         * Hints:
         * - Treat each sensor as one "sample" of the overall system
         * - Produce a final double result
         * - Use Stream numeric aggregation
         */

        return records.stream()
                .mapToDouble(record -> record.getAverage())
                .average()
                .orElse(0.0);
    }


    /**
     * Partition sensors into:
     * - "stable"        : sensors where aggregateRecord's (max - min) <= threshold
     * - "high_variance" : sensors where aggregateRecord's (max - min) > threshold
     * Returns map with keys "stable" and "high_variance".
     */
    public static Map<String, List<AggregateRecord>> partitionByVarianceStability(
            Collection<AggregateRecord> records,
            double threshold) {

        Map<Boolean, List<AggregateRecord>> partitioned = records.stream()
        .collect(Collectors.partitioningBy(
                record -> record.getMax() - record.getMin() <= threshold));

        Map<String, List<AggregateRecord>> result = Map.of(
        "stable", List.copyOf(partitioned.get(true)),
        "high_variance", List.copyOf(partitioned.get(false)));

        return result;
    }
}
