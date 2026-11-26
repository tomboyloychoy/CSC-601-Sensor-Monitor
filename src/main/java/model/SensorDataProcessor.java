package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * TODO: Implement structured logging for sensor data processing.
 *
 * Requirements:
 * - Create logger using LoggerFactory
 * - Log 4 required events with structured format
 * - Use parameterized logging (no string concatenation!)
 * - Handle validation failures gracefully
 */
public class SensorDataProcessor {

    // Create static final logger
    private static final Logger logger = LoggerFactory.getLogger(SensorDataProcessor.class);

    /**
     * Processes sensor data with validation and logging.
     *
     * Required log events:
     * 1. data_received (INFO) - when data arrives
     * 2. data_validated (INFO) - when validation succeeds
     * 3. data_rejected (WARN) - when validation fails (include reason)
     * 4. processing_error (ERROR) - on unexpected exceptions
     *
     * @param sensorId unique sensor identifier
     * @param value sensor reading (0-100)
     * @param timestamp Unix timestamp in milliseconds
     */
    public void processData(String sensorId, double value, long timestamp) {
        // Log event=data_received with sensorId, value, timestamp
        logger.info("event=data_received sensorID={} value={} timestamp={}", sensorId, value, timestamp);
        try {
            // Create SensorData object (validates inputs)
            SensorData sensorData = new SensorData(sensorId, value, timestamp);
            // Log event=data_validated with sensorId, value
            logger.info("event=data_validated sensorID={} value={}", sensorId, value);

            // Additional processing goes here...
            if (sensorId.equals("EXCEPTION")) {
                throw new RuntimeException("Fake processing error");
            }
        } catch (IllegalArgumentException e) {
            // Log event=data_rejected with sensorId and exception reason/message
            logger.warn("event=data_rejected sensorID={} reason={}", sensorId, e.getMessage());

        } catch (Exception e) {
            // Log event=processing_error with sensorId, error message, and exception
            logger.error("event=processing_error sensorID={} message={}", sensorId, e.getMessage(), e);
        }
    }

    // Add main method to test your logging
    public static void main(String[] args) {
        SensorDataProcessor processor = new SensorDataProcessor();

        // Test valid data
        processor.processData("S1", 25.0, System.currentTimeMillis());

        // Test invalid data (null sensorId)
        processor.processData(null, 25.0, System.currentTimeMillis());

        // Test invalid data (negative value)
        processor.processData("S2", -5.0, System.currentTimeMillis());

        // Test invalid data (future timestamp)
        long futureTime = System.currentTimeMillis() + 100000;
        processor.processData("S3", 25.0, futureTime);

        // Test unexpected error 
        processor.processData("EXCEPTION", 25.0, System.currentTimeMillis());
    }
}