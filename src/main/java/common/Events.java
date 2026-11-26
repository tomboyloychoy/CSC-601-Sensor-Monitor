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

    /** Event: TCP connection opened (ip, port, timestamp) */
    public static final String CONNECTION_OPENED = "connection_opened";

    /** Event: Sensor data received (sensorId, value, timestamp) */
    public static final String DATA_RECEIVED = "data_received";

    /** Event: Sensor data validated successfully (sensorId, value) */
    public static final String DATA_VALIDATED = "data_validated";

    /** Event: Sensor data successfully aggregated (sensorId, value) */
    public static final String DATA_AGGREGATED = "data_aggregated";

    /** Event: Validation failed (sensorId, reason) */
    public static final String DATA_REJECTED = "data_rejected";

    /** Event: Unexpected error during processing (ip, port, data-string) */
    public static final String PROCESSING_ERROR = "processing_error";

    /** Event: TCP connection closed (ip, port, duration) */
    public static final String CONNECTION_CLOSE = "connection_close";

    /** Event: Gateway shutdown initiated */
    public static final String SHUTDOWN_INITIATED = "shutdown_initiated";

    /** Event: Gateway shutdown completed */
    public static final String SHUTDOWN_COMPLETED = "shutdown_completed";
    // ==========================
    // CLIENT EVENTS
    // ==========================

    /** Event: Attempting connection to gateway (ip, port) */
    public static final String CONNECTION_ATTEMPT = "connection_attempt";

    /** Event: Retrying connection after failure (retryCount, delayMs) */
    public static final String RETRY_CONNECTION = "retry_connection";

    /** Event: Data successfully sent (sensorId, value, timestamp) */
    public static final String DATA_SENT = "data_sent";

    /** Event: Acknowledgment received (response, roundTripMs) */
    public static final String ACK_RECEIVED = "ack_received";
}
