package common;

/**
 * Centralized list of standardized event names used for logging
 * across both client and gateway components.
 *
 * Each constant also includes a comment describing what metadata
 * should be included in the log entry to ensure consistency.
 */
public final class Events {

    private Events() {}

    // ==========================
    // GATEWAY EVENTS
    // ==========================

    // Server lifecycle events
    //-----------------------
    /** Event: Gateway Server started (port) */
    public static final String SERVER_STARTED = "server_started";

    /** Event: Gateway Server shutdown sequence started (timestamp) */
    public static final String SHUTDOWN_INITIATED = "shutdown_initiated";

    /** Event: Gateway Server shutdown sequence completed (timestamp) */
    public static final String SHUTDOWN_COMPLETE = "shutdown_complete";

    /** Event: Gateway Server shutdown sequence completed (timestamp, reason) */
    public static final String SERVER_ERROR = "server_error";


    // Server events
    //-----------------------
    /** Event: TCP connection opened (ip, port, timestamp) */
    public static final String CONNECTION_OPENED = "connection_opened";

    /** Event: Connection closed (ip, port, durationMs) */
    public static final String CONNECTION_CLOSED = "connection_closed";
    /** Event: Unexpected error during server processing (ip, port, data-string, error, timestamp) or (error, timestamp, exception)*/
    public static final String PROCESSING_ERROR = "processing_error";


    // Data handling events
    //-----------------------
    /** Event: Sensor data received (sensorId, value, timestamp) */
    public static final String DATA_RECEIVED = "data_received";
    /** Event: Sensor data validated successfully (sensorId, value, timestamp) */
    public static final String DATA_VALIDATED = "data_validated";
    /** Event: Validation failed (sensorId, reason) */
    public static final String DATA_REJECTED = "data_rejected";
    /** Event: Sensor data aggregated (sensorId, count, min, max, avg) */
    public static final String DATA_AGGREGATED = "data_aggregated";


    // Health monitor events
    //-----------------------
    /** Event: Starting health monitor (interval_seconds, timestamp) */
    public static final String HEALTH_MONITOR_STARTED = "health_monitor_started";

    /** Event: Stopping health monitor (timestamp) */
    public static final String HEALTH_MONITOR_STOPPED = "health_monitor_stopped";

    /** Event: Sensor health - Per Sensor statistics snapshot (sensorId, count, min, max, average, timestamp) */
    public static final String SENSOR_STATISTICS = "sensor_statistics";

    /** Event: Sensor health - Overall system health snapshot(total_sensors, total_readings, system_average, timestamp) */
    public static final String HEALTH_SNAPSHOT = "health_snapshot";

    /** Event: Sensor health - Sensor with the highest average (sensorId, average, timestamp) */
    public static final String HIGHEST_AVERAGE_SENSOR = "highest_average_sensor";

    /** Event: Sensor health - Active sensor with min number of readings (event, count, timestamp) */
    public static final String ACTIVE_SENSORS = "active_sensors";

    /** Event: Sensor health - Sensor reading variance threshold partition (event, stable_count, high_variance_count, timestamp) */
    public static final String VARIANCE_PARTITION = "variance_partition";





    // ==========================
    // CLIENT EVENTS
    // ==========================

    /** Event: Attempting connection to gateway (ip, port) */
    public static final String CONNECTION_ATTEMPT = "connection_attempt";

    /** Event: Retrying connection after failure (sensorId, retryCount, delayMs) */
    public static final String RETRY_CONNECTION = "retry_connection";

    /** Event: Data successfully sent (sensorId, value, timestamp) */
    public static final String DATA_SENT = "data_sent";

    /** Event: Acknowledgment received (response, roundTripMs) */
    public static final String ACK_RECEIVED = "ack_received";

    // REST API events
    //-----------------------
    /** Event: REST API server started (port, timestamp) */
    public static final String REST_API_STARTED = "rest_api_started";
    /** Event: REST API server stopped (timestamp) */
    public static final String REST_API_STOPPED = "rest_api_stopped";
    /** Event: REST request received (method, path, timestamp) */
    public static final String REST_REQUEST_RECEIVED = "rest_request_received";
    /** Event: REST response sent successfully (method, path, status, timestamp) */
    public static final String REST_RESPONSE_SENT = "rest_response_sent";
    /** Event: REST API input validation failed (path, reason, timestamp) */
    public static final String REST_VALIDATION_FAILED = "rest_validation_failed";
    /** Event: REST API internal processing error (path, error, timestamp) */
    public static final String REST_INTERNAL_ERROR = "rest_internal_error";




}
