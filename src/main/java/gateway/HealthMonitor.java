package gateway;

import common.Events;
import model.AggregateRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * HealthMonitor
 * ----------------------------------------------------------
 * PURPOSE:
 * - Periodically report system-wide sensor statistics.
 * - Produce per-sensor logs and overall system health logs.
 * - Integrate Stream-based analytics from GatewayAnalyzer.
 * <p>
 * ARCHITECTURE ROLE:
 * - Owned by GatewayServer (only one instance).
 * - The monitoring runs on a dedicated scheduler thread.
 * - Called once every fixed interval (configured by server).
 * <p>
 * ALL LOGGING MUST USE Events.java CONSTANTS.
 */
public class HealthMonitor {
    // ------ Health Monitor Settings ------------
    // Interval for the health check scheduler
    private static final long PERIODIC_HEALTH_CHECK_DURATION = 15L;
    // Waiting time for the scheduler before forced shutdown
    private static final long SCHEDULER_STOP_TIMEOUT = 5L;
    // Number of records received from sensors to be considered as active
    private static final long MIN_READINGS_FOR_ACTIVE_SENSOR = 5;
    // Threshold of sersor value variation (max-min) to be considered as unstable
    private static final double MIN_VARIANCE_FOR_STABLE_PARTITION = 5.0;

    private static final Logger logger = LoggerFactory.getLogger(HealthMonitor.class);

    /**
     * A dedicated scheduler used ONLY for periodic reporting.
     * This object must live for the entire lifetime of the gateway.
     * Uses a single background thread to schedule tasks at fixed intervals using the scheduler.
     * Must also be shut down gracefully when shutting down GatewayServer
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);


    /**
     * Begins periodic health checking at the specified fixed intervals.
     */
    public void startPeriodicHealthCheck() {
        /* Log health_monitor_started
         * Configure scheduler to call reportCurrentStatistics() at fixed intervals.
         * HINTS:
         * - Look for a method in ScheduledExecutorService that supports
         * “run something repeatedly with a fixed rate”.
         * - Use the PERIODIC_HEALTH_CHECK_DURATION for both initial delay and period.
         * - The scheduled call should be a small lambda that calls reportCurrentStatistics().
         * - Do NOT use Thread.sleep() or manual loops.
         */
        logger.info("event={} interval_seconds={} timestamp={}",
                Events.HEALTH_MONITOR_STARTED,
                PERIODIC_HEALTH_CHECK_DURATION,
                System.currentTimeMillis());
        scheduler.scheduleAtFixedRate(
                () -> reportCurrentStatistics(),
                PERIODIC_HEALTH_CHECK_DURATION,
                PERIODIC_HEALTH_CHECK_DURATION,
                TimeUnit.SECONDS);
    }


    /**
     * Produces a full snapshot of system statistics.
     * This is called periodically AND during system shutdown.
     */
    private void reportCurrentStatistics() {
        /* 1. Retrieve the aggregates snapshot of sensor records from GatewayHandler
         * If no sensors exist yet, Log: event=health_snapshot status="no_data" and return
         *
         * 2. For each sensor, log a SENSOR_STATISTICS event.
         *
         * 3. Retrive system analytics using GatewayAnalyzer:
         * - Find highest-average sensor and log HIGHEST_AVERAGE_SENSOR
         * - Identify “active” sensors based on MIN_READINGS_FOR_ACTIVE_SENSOR and log ACTIVE_SENSORS
         * - Partition sensors into “stable” and “high_variance” and log VARIANCE_PARTITION
         *
         * 4. Calculate overall system health snapshot:
         * - Compute total number of readings
         * - Compute system-wide average reading
         * - Log HEALTH_SNAPSHOT event with appropriate information
         *
         * HINTS:
         * The snapshot from GatewayHandler gives you one object per sensor,
         * already containing min, max, count, average.
         * You do NOT need to recalculate statistics yourself.
         * Make sure each logging block includes all required fields.
         * Use try-catch block for all calculations
         * Catch exception at the end and log PROCESSING_ERROR
         */
        try {
            // 1. Retrieve the aggregates snapshot of sensor records from GatewayHandler
            List<AggregateRecord> records = GatewayHandler.getAggregatesSnapshot().stream()
                    .collect(Collectors.toList());
            long timestamp = System.currentTimeMillis();

            if (records.isEmpty()) {
                logger.info("event={} status=no_data timestamp={}",
                        Events.HEALTH_SNAPSHOT, timestamp);
                return;
            }

            //For each sensor, log a SENSOR_STATISTICS event.
            records.stream().forEach(record -> logger.info(
                    "event={} sensorId={} count={} min={} max={} average={} timestamp={}",
                    Events.SENSOR_STATISTICS,
                    record.getSensorId(),
                    record.getCount(),
                    record.getMin(),
                    record.getMax(),
                    record.getAverage(),
                    timestamp));
            
            //  3. Retrive system analytics using GatewayAnalyzer:

            // Find highest-average sensor and log HIGHEST_AVERAGE_SENSOR
            GatewayAnalyzer.findHighestAverageSensor(records).ifPresent(record ->
                    logger.info("event={} sensorId={} average={} timestamp={}",
                            Events.HIGHEST_AVERAGE_SENSOR,
                            record.getSensorId(),
                            record.getAverage(),
                            timestamp));

            // Identify “active” sensors based on MIN_READINGS_FOR_ACTIVE_SENSOR and log ACTIVE_SENSORS
            List<AggregateRecord> activeSensors =
                    GatewayAnalyzer.getActiveSensors(records, MIN_READINGS_FOR_ACTIVE_SENSOR);
            logger.info("event={} count={} sensorIds={} timestamp={}",
                    Events.ACTIVE_SENSORS,
                    activeSensors.size(),
                    activeSensors.stream().map(record -> record.getSensorId()).toList(),
                    timestamp);

            // Partition sensors into “stable” and “high_variance” and log VARIANCE_PARTITION
            Map<String, List<AggregateRecord>> variancePartitions =
                    GatewayAnalyzer.partitionByVarianceStability(
                            records, MIN_VARIANCE_FOR_STABLE_PARTITION);
            logger.info("event={} stable_count={} high_variance_count={} timestamp={}",
                    Events.VARIANCE_PARTITION,
                    variancePartitions.get("stable").size(),
                    variancePartitions.get("high_variance").size(),
                    timestamp);
            
            // 4. Calculate overall system health snapshot:
            // Compute total number of readings
            long totalReadings = records.stream()
                    .mapToLong(record -> record.getCount())
                    .sum();
            //  Compute system-wide average reading
            double systemAverage = GatewayAnalyzer.getSystemAverageReading(records);

            // Log HEALTH_SNAPSHOT event with appropriate information
            logger.info("event={} total_sensors={} total_readings={} system_average={} timestamp={}",
                    Events.HEALTH_SNAPSHOT,
                    records.size(),
                    totalReadings,
                    systemAverage,
                    timestamp);
        } catch (Exception e) {
            logger.error("event={} timestamp={} error={}",
                    Events.PROCESSING_ERROR, System.currentTimeMillis(), e.getMessage(), e);
        }
    }


    /**
     * Stops the periodic health check scheduler gracefully.
     */
    public void stopHealthCheck() {
        /* Log HEALTH_MONITOR_STOPPED event.
         * Initiate shutdown of the scheduler.
         * Await termination of the scheduler to prevent new tasks and allow existing tasks to finish.
         * Forced shutdown if SCHEDULER_STOP_TIMEOUT expires.
         * Do NOT use System.exit(), Runtime hooks, or exceptions.
         */
        // Log HEALTH_MONITOR_STOPPED event.
        logger.info("event={} timestamp={}",
                Events.HEALTH_MONITOR_STOPPED, System.currentTimeMillis());
        // Initiate shutdown of the scheduler.        
        scheduler.shutdown();

        // Await termination of the scheduler to prevent new tasks and allow existing tasks to finish. Forced shutdown if SCHEDULER_STOP_TIMEOUT expires.
        try {
            if (!scheduler.awaitTermination(SCHEDULER_STOP_TIMEOUT, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            logger.error("event={} timestamp={} error={}",
                    Events.PROCESSING_ERROR, System.currentTimeMillis(), e.getMessage(), e);
        }

        reportCurrentStatistics();
    }
}
