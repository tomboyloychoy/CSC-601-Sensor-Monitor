package model;

/**
 * TODO: Implement this class using TDD!
 *
 * Requirements:
 * - Immutable (use 'final' for all fields)
 * - Validate all inputs in constructor
 * - Throw IllegalArgumentException for invalid data
 *
 * Fields:
 * - String sensorId (not null, not empty)
 * - double value (>= 0, <= 100)
 * - long timestamp (> 0, not in future)
 */
public final class SensorData {
    

    // TODO: Add private final fields here
    private final String sensorId;
    private final double value;
    private final long timestamp;
    /**
     * Constructor - validate ALL inputs!
     *
     * @param sensorId unique sensor identifier
     * @param value sensor reading (0-100)
     * @param timestamp Unix timestamp in milliseconds
     * @throws IllegalArgumentException if any input is invalid
     */
    public SensorData(String sensorId, double value, long timestamp) {
        

        //Validate sensorId (not null, not empty)
        validateSensorId(sensorId);

        // Validate value (>= 0, <= 100)
        validateValue(value);
        
        // Validate timestamp (> 0, not in future)
        validateTimestamp(timestamp);

        // Assign to fields
        this.sensorId = sensorId;
        this.value = value;
        this.timestamp = timestamp;
    }

    private void validateSensorId(String sensorId) {
        if (sensorId == null || sensorId.isEmpty()) {
            throw new IllegalArgumentException("Sensor ID cannot be null or empty");
        }
    }

    private void validateValue(double value) {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("Value must be between 0 and 100");
        }
    }

    private void validateTimestamp(long timestamp) {
        if (timestamp <= 0 || timestamp > System.currentTimeMillis()) {
            throw new IllegalArgumentException("Timestamp must be greater than 0 and not in the future");
        }
    }

    // Getters 
    public String getSensorId() { 
        return sensorId;
     }

    public double getValue() { 
        return value; 
    }
    public long getTimestamp() { 
        return timestamp; 
    }
    
}
