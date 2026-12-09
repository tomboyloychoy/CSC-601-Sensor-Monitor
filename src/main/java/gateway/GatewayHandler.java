package gateway;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import common.Events;
import model.AggregateRecord;
import model.SensorData;
import model.SensorDataProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles a single client connection for the Gateway.
 * Reads sensor data from the client, validates it, and sends acknowledgment.
 */
public class GatewayHandler implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(GatewayHandler.class);
    
    private static final Gson gson = new Gson();

    private final Socket clientSocket;

    private static final ConcurrentHashMap<String, AggregateRecord> aggregates = new ConcurrentHashMap<>();


    public GatewayHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        handleConnection();
    }

    public void handleConnection() {
        /* TODO
         * ────────────────────────────────────────────────
         * STEP-BY-STEP IMPLEMENTATION GUIDE
         * ────────────────────────────────────────────────
         * Record start time → Instant start = Instant.now();
         * Retrieve client host address and port
         * Log connection-opened event with appropriate parameters
         *
         * Use try-with-resources to create:
         *       BufferedReader (for receiving) and PrintWriter (for responding) instances
         *
         * Read one line as string and log data-received with appropriate parameters
         *
         * Parse JSON as SensorData object
         *     On JsonSyntaxException → log data-rejected event (reason="Invalid JSON")
         *     respond to client with "ERROR: Invalid JSON")
         *
         * Process using SensorDataProcessor:
         *     Log data-validated event and respond ("OK") to client
         *
         * Catch IllegalArgumentException → log data-rejected event
         *
         * Catch Exception → log processing-error event
         *
         * Finally:
         *     Calculate Duration.between(start, Instant.now());
         *     Log connection-closed event with appropriate parameters
         *     Close connected client socket (use try-catch with catch for processing-error exception)
         *
         */
        Instant start = Instant.now();

        String clientHost = clientSocket.getInetAddress().getHostAddress();
        int clientPort = clientSocket.getPort();

        logger.info("event={} ip={} port={} timestamp={}", Events.CONNECTION_OPENED, clientHost, clientPort, start);

        String json = null;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            json = in.readLine();
            JsonObject receivedData = gson.fromJson(json, JsonObject.class);
                logger.info("event={} sensorId={} value={} timestamp={}",
                        Events.DATA_RECEIVED,
                        receivedData.get("sensorId").getAsString(),
                        receivedData.get("value").getAsDouble(),
                        receivedData.get("timestamp").getAsLong());
            try {
                SensorData data = gson.fromJson(json, SensorData.class);

                new SensorDataProcessor().processData(data.getSensorId(), data.getValue(), data.getTimestamp());
                logger.info("event={} sensorId={} value={}", Events.DATA_VALIDATED, data.getSensorId(), data.getValue());

                aggregateData(data);
                logger.info("event={} sensorId={} value={}", Events.DATA_AGGREGATED, data.getSensorId(), data.getValue());
                
                out.println("OK");
            } catch (JsonSyntaxException e) {
                logger.warn("event={} data={} reason=Invalid JSON", Events.DATA_REJECTED, json);
                out.println("ERROR: Invalid JSON");
            } catch (IllegalArgumentException e) {
                logger.warn("event={} error={}", Events.DATA_REJECTED, e.getMessage(), e);
            }
        } catch (Exception e) {
            logger.error("event={} ip={} port={} data={}", Events.PROCESSING_ERROR, clientHost, clientPort, json, e);
        } finally {
            Duration duration = Duration.between(start, Instant.now());
            logger.info("event={} ip={} port={} duration={}ms", Events.CONNECTION_CLOSED, clientHost, clientPort, duration.toMillis());
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.error("event={} ip={} port={} data={}", Events.PROCESSING_ERROR, clientHost, clientPort, json, e);
            }
        }
    }

    public static void aggregateData(SensorData data) {
        aggregates.computeIfAbsent(data.getSensorId(), sensorId -> new AggregateRecord(sensorId)).update(data.getValue());
    }

    public static Collection<AggregateRecord> getAggregatesSnapshot() {
        return Collections.unmodifiableCollection(aggregates.values());
    }

  
}
