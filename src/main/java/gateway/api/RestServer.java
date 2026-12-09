package gateway.api;

import com.google.gson.Gson;
import common.Events;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.javalin.Javalin;

/**
 * RestServer - starts/stops the Javalin REST server on a dedicated port.
 *
 * Design:
 * - The server runs in the same JVM as GatewayServer (different port).
 * - ApiController registers routes on start.
 */
public class RestServer {

    private static final Logger logger = LoggerFactory.getLogger(RestServer.class);
    private static final Gson gson = new Gson();

    private final int port;
    private final ApiController apiController;
    private Javalin app;

    public RestServer(int port) {
        this.port = port;
        this.apiController = new ApiController();
    }


    /**
     * Start Javalin and register routes.
     */
    public void start() {
        // Create Javalin instance
        app = Javalin.create(config -> {
            // minimal configuration
            config.http.defaultContentType = "application/json";
            config.plugins.enableCors(cors -> {
                cors.add(corsConfig -> {
                    corsConfig.anyHost(); // Allow all origins: *
                });
            });
            config.showJavalinBanner = false;
        });

        // Register routes
        apiController.registerRoutes(app);

        // Start server
        app.start(port);

        logger.info("event={} port={} timestamp={}", Events.REST_API_STARTED, port, System.currentTimeMillis());
    }

    /**
     * Stop the Javalin server.
     */
    public void stop() {
        if (app != null) {
            try {
                app.stop();
                logger.info("event={} timestamp={}", Events.REST_API_STOPPED, System.currentTimeMillis());
            } catch (Exception e) {
                logger.error("event={} message={}", Events.REST_INTERNAL_ERROR, e.getMessage(), e);
            }
        }
    }

}
