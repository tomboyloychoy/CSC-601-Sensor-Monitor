package gateway;

import common.Events;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import gateway.api.RestServer;

/**
 * GatewayServer
 * -----------------------
 * Purpose:
 * - Start a TCP server on port 9090.
 * - Continuously accept client connections.
 * - Accepts sensor data in JSON format
 * - Validates data and responds with acknowledgment
 *  - Logs all structured events using the Events constants
 * - For each connection, delegate processing to GatewayHandler.
 * Design:
 * - Single-threaded (sequential handling)
 * - Logs all key lifecycle events (startup, connection accepted, errors).
 */
public class GatewayServer {

    private static final Logger logger = LoggerFactory.getLogger(GatewayServer.class);
    private static final int THREAD_COUNT = Math.max(2, Runtime.getRuntime().availableProcessors() * 2);
    private final ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
    private final HealthMonitor healthMonitor = new HealthMonitor();
    private static volatile boolean running = true;

    private static final int REST_PORT = 8080;
    private final RestServer restServer;

    // Server Configuration Details
    public static final int PORT = 9090;

    public GatewayServer() {
        restServer = new RestServer(REST_PORT);
    }

    public static void main(String[] args) {
        new GatewayServer().startServer();
    }

    /**
     * Starts the server and enters the accept loop.
     * Uses try-with-resources for safety.
     */
    public void startServer() {
        /* TODO
        * ────────────────────────────────────────────────
         * STEP-BY-STEP IMPLEMENTATION GUIDE
         * ────────────────────────────────────────────────
         * Log startup event connection-opened with appropriate parameters
         *
         * Open ServerSocket using try-with-resources
         *
         *      Use while(true):
         *          accept client socket
         *          log connection-accepted event
         *          pass connected client instance to GatewayHandler's handleConnection
         *
         * Catch IOException -> log processing error with message and trace
         * */

        try {
            restServer.start();
        } catch (Exception e) {
            logger.error("event={} message={}", Events.SERVER_ERROR, e.getMessage(), e);
        }


        String serverIp = "0.0.0.0";
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            try {
                serverIp = InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException ignored) {} 
            
            logger.info("event={} ip={} port={} timestamp={}", Events.SERVER_STARTED, serverIp, PORT, System.currentTimeMillis());

            healthMonitor.startPeriodicHealthCheck();
            addShutdownHook();

            while (running) {
                Socket clientSocket = serverSocket.accept();
                logger.info("event=connection_accepted ip={} port={} timestamp={}", // no Event for connection-accepted
                        clientSocket.getInetAddress().getHostAddress(),
                        clientSocket.getPort(),
                        System.currentTimeMillis());
                executor.submit(new GatewayHandler(clientSocket));
            }
        } catch (IOException e) {
            logger.error("event={} ip={} port={} data={}", Events.PROCESSING_ERROR, serverIp, PORT, e.getMessage(), e);
        }
    }

    private void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("event={} message=Server shutting down gracefully", Events.SHUTDOWN_INITIATED);
            running = false;
            healthMonitor.stopHealthCheck();

            try {
                restServer.stop();
            } catch (Exception e) {
                logger.error("event={} message=Failed to stop REST server", Events.PROCESSING_ERROR, e);
            }

            // TODO:
            // use try-catch
            // call executor’s shutdown
            // if executor waiting to terminate for 5 seconds,
            // call executor’s shotdownNow (forced stop)
            // catch InterruptedException and call executor’s shutdownNow (forced stop)

            try {
                executor.shutdown();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
            logger.info("event={} message=All tasks terminated", Events.SHUTDOWN_COMPLETE);
        }));
    }
}


