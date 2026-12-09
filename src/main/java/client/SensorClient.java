package client;

import com.google.gson.Gson;
import common.Events;
import model.SensorData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.time.Instant;
import java.time.Duration;
import java.util.Random;

/**
 * SensorClient
 * -----------------------
 * Purpose:
 * - Simulate a remote IoT device sending SensorData JSON to the gateway.
 * - Auto-detect the interface IP (not localhost).
 * - Retry connection if the gateway is unavailable.
 * - Log all key events for traceability.
 * <p>
 * Design:
 * - main() is a thin wrapper that delegates to connectAndSendData()
 * - connectAndSendData() encapsulates retry logic
 * - Uses Gson for JSON serialization
 */
public class SensorClient {

    private static final Logger logger = LoggerFactory.getLogger(SensorClient.class);
    private static final Gson gson = new Gson();

    private static final int GATEWAY_PORT = 9090;
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 2000L;

    private  final String sensorId;

    private static final String GATEWAY_IP = findLocalIPAddress();

    // Sample data to send
    String sensorIdSample = "S1";
    Double valueSample = 25.0;
    Long timestampSample = System.currentTimeMillis();

    public SensorClient() {
        this.sensorId = "default-sensor";
    }

    public SensorClient(String sensorId) {
        this.sensorId = sensorId;
    }

    public static void main(String[] args) {
        SensorClient client = new SensorClient("S-01");
        client.sensorClientSimulator(5, 1);
    }

    /**
     * Establish connection and send JSON payload with retry logic.
     */
    public void connectAndSendData(SensorData data) {
        /* TODO
         * Create SensorData data instance with the above xSample variables.
         *
         *  use a for-loop MAX_RETRIES number of time
         *      use try-with-resources to create Socket, BufferedReader, and PrintWriter objects
         *          Convert data to json and save as string
         *          log connect-attempt event with appropriate parameters         *
         *          send json string and receive response from server
         *          log ack-received event with appropriate parameters
         *       catch io-exception ->
         *          log retry-connection event with appropriate parameters
         *          use the method: Thread.sleep(RETRY_DELAY_MS) to wait (within nested InterruptedException try-catch)
         */
        // SensorData data = new SensorData(sensorIdSample, valueSample, timestampSample);
        

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            Instant start = Instant.now();

            try (Socket socket = new Socket(GATEWAY_IP, GATEWAY_PORT);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {
                String json = gson.toJson(data);
                
                logger.info("event={} ip={} port={}", Events.CONNECTION_ATTEMPT, GATEWAY_IP, GATEWAY_PORT);

                out.println(json);
                logger.info("event={} sensorId={} value={} timestamp={}", Events.DATA_SENT, data.getSensorId(), data.getValue(), data.getTimestamp());

                String response = in.readLine();
                long roundTripMs = Duration.between(start, Instant.now()).toMillis();
                logger.info("event={} response={} roundTripMs={}", Events.ACK_RECEIVED, response, roundTripMs);
                return;
            } catch (IOException e) {
                    
                logger.warn("event={} retryCount={} delayMs={} error={}", Events.RETRY_CONNECTION, attempt, RETRY_DELAY_MS, e.getMessage());
                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException interruptedException) {
                        logger.error("event={} error={}", Events.PROCESSING_ERROR, interruptedException.getMessage(), interruptedException);
                        return;
                    }
                }
            } finally {
                long durationMs = Duration.between(start, Instant.now()).toMillis();
                logger.info("event={} ip={} port={} duration={}ms", Events.CONNECTION_CLOSED, GATEWAY_IP, GATEWAY_PORT, durationMs);
                
            }
        }
    }

    /**
     * Detects the system's outbound (non-localhost) IP address.
     */
    public static String findLocalIPAddress() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        } catch (Exception e) {
            logger.warn("{} fallback=localhost", Events.PROCESSING_ERROR);
            return "127.0.0.1";
        }
    }

    public void sensorClientSimulator(int numReadings, int maxDelaySecs){

        Random random = new Random();
        for (int reading = 0; reading < numReadings; reading++) {
            SensorData data = new SensorData(sensorId, random.nextInt(100) + 1, System.currentTimeMillis());
            connectAndSendData(data);

            
            int delaySecs = random.nextInt(maxDelaySecs) + 1;
            try {
                Thread.sleep(delaySecs * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("event={} error={}", Events.PROCESSING_ERROR, e.getMessage(), e);
                return;
            }
           
            
        }
    }
}
