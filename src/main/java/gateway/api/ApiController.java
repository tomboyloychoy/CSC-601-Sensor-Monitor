package gateway.api;

import com.google.gson.Gson;
import common.Events;
import gateway.GatewayHandler;
import gateway.GatewayAnalyzer;
import model.AggregateRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.javalin.Javalin;
import io.javalin.http.Context;


import java.util.*;
import java.util.stream.Collectors;

/**
 * ApiController: registers REST endpoints for health/analytics.
 *  This class handles request processing, runs analytics, and returns JSON results.
 *
 * Routes:
 * GET  /api/health/all                 - all sensor aggregates
 * GET  /api/health/highest-average     - top sensor (by average)
 * GET  /api/health/active?min=5        - sensors with count >= min
 * GET  /api/health/system-average      - system average (mean of averages)
 * GET  /api/health/partition?threshold=12.0   - stable / high_variance partition
 *
 *
 * Sample outputs with received data from S-01 (4 records) and S-02 (2 records):
 * curl -X GET http://localhost:8080/api/health/all
 * [{"sensorId":"S-02","count":2,"sum":71.1549108186779,"min":19.540236024148548,"max":51.61467479452936,"average":35.57745540933895},
 * {"sensorId":"S-01","count":4,"sum":208.4035507944282,"min":36.55290332956134,"max":71.84635094589842,"average":52.10088769860705}]
 *
 * curl -X GET http://localhost:8080/api/health/highest-average
 * {"sensorId":"S-01","count":4,"sum":208.4035507944282,"min":36.55290332956134,"max":71.84635094589842,"average":52.10088769860705}
 *
 * curl -X GET http://localhost:8080/api/health/active?min=3
 * [{"sensorId":"S-01","count":4,"sum":208.4035507944282,"min":36.55290332956134,"max":71.84635094589842,"average":52.10088769860705}]
 *
 * curl -X GET http://localhost:8080/api/health/system-average
 * {"system_average":43.839171553973}
 *
 * curl -X GET http://localhost:8080/api/health/partition?threshold=35
 * {
 * "high_variance":[{"sensorId":"S-01","count":4,"sum":208.4035507944282,"min":36.55290332956134,"max":71.84635094589842,"average":52.10088769860705}],
 * "stable":[{"sensorId":"S-02","count":2,"sum":71.1549108186779,"min":19.540236024148548,"max":51.61467479452936,"average":35.57745540933895}]
 * }
 *
 * curl -X get http://localhost:8080/api/status
 * {"status":"ok","timestamp":1764659412831}
 */


public class ApiController {

    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);
    private static final Gson gson = new Gson();

    // Default path prefix for all health endpoints
    private static final String PREFIX = "/api/health";

    /**
     * Register all six API routes with the provided Javalin application instance.
     * Use the prefix '/api/health' for analytics routes and map each route to its corresponding handler method.
     *
     * @param app The Javalin application instance.
     */
    public void registerRoutes(Javalin app) {
        // Register the GET /api/health/all route and map it to handleGetAll()
        app.get(PREFIX + "/all", ctx -> {
            handleGetAll(ctx);
        });

        // Register the GET /api/health/highest-average route and map it to handleHighestAverage().
        app.get(PREFIX + "/highest-average", ctx -> {
            handleHighestAverage(ctx);
        });
        

        // Register the GET /api/health/active route and map it to handleActiveSensors().
        app.get(PREFIX + "/active", ctx -> {
            handleActiveSensors(ctx);
        });

        // Register the GET /api/health/system-average route and map it to handleSystemAverage().
        app.get(PREFIX + "/system-average", ctx -> {
            handleSystemAverage(ctx);
        });

        // Register the GET /api/health/partition route and map it to handlePartitionByVariance().
        app.get(PREFIX + "/partition", ctx -> {
            handlePartitionByVariance(ctx);
        });

        // Register the GET /api/status endpoint. This is a simple endpoint that must return
        // {"status": "ok", "timestamp": <current time in ms>}.
        app.get("/api/status", ctx -> {
            logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());

            Map<String, Object> status = Map.of(
                    "status", "ok",
                    "timestamp", System.currentTimeMillis());
            String json = gson.toJson(status);
            ctx.contentType("application/json");
            ctx.result(json);

            logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200);
        });

    }

    //----------------------------------------------------------------------
    // Handlers
    //----------------------------------------------------------------------

    private void handleGetAll(Context ctx) {
        /*
        Log the start of the request (Events.REST_REQUEST_RECEIVED).

        Try:
        - Get the snapshot of all aggregates from GatewayHandler
        - Convert AggregateRecord collection objects to List of Map using AggregateRecord's toMap()
        - - Hint: use [stream --> map --> collect] to generate List<Map<String,Object>>

        - Serialize the result list to a JSON string using Gson and set it as the context result
        - Log the successful response (Events.REST_RESPONSE_SENT, status 200).

        Catch: Exception
        - On failure, log an internal error (Events.REST_INTERNAL_ERROR) and return HTTP 500
        - with a simple JSON error object: {"error": "internal_error"}.
         */
        logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());
        try {
            Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();
            List<Map<String, Object>> result = aggregates.stream()
                    .map(record -> record.toMap())
                    .collect(Collectors.toList());
            String json = gson.toJson(result);
            ctx.contentType("application/json");
            ctx.result(json);
            logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200);
        } catch (Exception e) {
            logger.error("event={} path={} message={}", Events.REST_INTERNAL_ERROR, ctx.path(), e.getMessage(), e);
            ctx.status(500);
            ctx.contentType("application/json");
            ctx.result(gson.toJson(Map.of("error", "internal_error")));
        }
    }

    private void handleHighestAverage(Context ctx) {
        /*
        Log the start of the request (Events.REST_REQUEST_RECEIVED).

        Try:
        - Get the snapshot of all aggregates from GatewayHandler
        - Use GatewayAnalyzer's findHighestAverageSensor() to find the Optional-type result

        - If result is present, convert the record to Map<String, Object> using AggregateRecord's toMap()
        - - Serialize the result Map to JSON and set the context result
        - - Log the successful response (Events.REST_RESPONSE_SENT, status 200)
        - If result not present (no data), set the status to HTTP 204 (No Content) and return an empty result
        - - Log the successful response (Events.REST_RESPONSE_SENT, status 204)

        Catch: Exception
        - On failure, log an internal error (Events.REST_INTERNAL_ERROR) and return HTTP 500
        - with a simple JSON  object: {"error": "internal_error"}.
         */
        logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());

        try{
            Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();
            Optional<AggregateRecord> highestAverageSensor = GatewayAnalyzer.findHighestAverageSensor(aggregates);

            if (highestAverageSensor.isPresent()){
                Map<String, Object> result = highestAverageSensor.get().toMap();
                ctx.result(gson.toJson(result));
                ctx.status(200);
                ctx.contentType("application/json");
                logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200); 
            }
            else{
                ctx.status(204);
                logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 204); 
            }

        }
        catch (Exception e){
            logger.error("event={} path={} message={}", Events.REST_INTERNAL_ERROR, ctx.path(), e.getMessage(), e);
            ctx.status(500);
            ctx.contentType("application/json");
            ctx.result(gson.toJson(Map.of("error", "internal_error")));
        }
    }

    private void handleActiveSensors(Context ctx) {
        /*
        Log the start of the request (Events.REST_REQUEST_RECEIVED).

        Try:
        - Attempt to parse the 'min' query parameter. Default to min=1 if not provided.
        - - Use a try-catch block with Long.parseLong to validate the parameter.
        - - Catch NumberFormatException
        - - - - If parsing fails, log a warning (Events.REST_VALIDATION_FAILED).
        - - - - return HTTP 400 (Bad Request) with simple JSON object: {"error", "invalid 'min' parameter"}

        - Get the snapshot of all aggregates from GatewayHandler
        - Use GatewayAnalyzer's getActiveSensors() with min parameter to find the List-type result
        - Convert AggregateRecord collection objects to List of Map using AggregateRecord's toMap()
        - - Hint: use [stream --> map --> collect] to generate List<Map<String,Object>>

        - Serialize the result list to JSON and set the context result
        - Log the successful response (Events.REST_RESPONSE_SENT, status 200)

        Catch: Exception
        - On failure, log an internal error (Events.REST_INTERNAL_ERROR) and return HTTP 500
        - with a simple JSON error object: {"error": "internal_error"}.
         */
        logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());

        try {
            String minParameter = ctx.queryParam("min");
            long minReadings;
            try {
                minReadings = minParameter == null ? 1 : Long.parseLong(minParameter);
            } catch (NumberFormatException e) {
                logger.warn("event={} path={} parameter=min", Events.REST_VALIDATION_FAILED, ctx.path());
                ctx.status(400);
                ctx.contentType("application/json");
                ctx.result(gson.toJson(Map.of("error", "invalid 'min' parameter")));
                return;
            }
            

            Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();
            List<Map<String, Object>> result = GatewayAnalyzer.getActiveSensors(aggregates, minReadings)
                    .stream()
                    .map(record -> record.toMap())
                    .collect(Collectors.toList());

            ctx.contentType("application/json");
            ctx.status(200);
            ctx.result(gson.toJson(result));
            logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200);
        } catch (Exception e) {
            logger.error("event={} path={} message={}", Events.REST_INTERNAL_ERROR, ctx.path(), e.getMessage(), e);
            ctx.status(500);
            ctx.contentType("application/json");
            ctx.result(gson.toJson(Map.of("error", "internal_error")));
        }
    }

    private void handleSystemAverage(Context ctx) {
        /*
        Log the start of the request (Events.REST_REQUEST_RECEIVED).

        Try:
        - Get the snapshot of all aggregates from GatewayHandler
        - Use GatewayAnalyzer's getSystemAverageReading() to calculate the overall system average
        - Package the result into a Map<String, Object>: {"system_average": <value>}

        - Serialize the result Map to JSON and set the context result
        - Log the successful response (Events.REST_RESPONSE_SENT, status 200)

        Catch: Exception
        - On failure, log an internal error (Events.REST_INTERNAL_ERROR) and return HTTP 500
        - with a simple JSON  object: {"error": "internal_error"}.
         */
        logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());

        try {
            Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();
            double systemAverage = GatewayAnalyzer.getSystemAverageReading(aggregates);
            Map<String, Object> result = Map.of("system_average", systemAverage);

            ctx.contentType("application/json");
            ctx.status(200).result(gson.toJson(result));
            logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200);
        } catch (Exception e) {
            logger.error("event={} path={} message={}", Events.REST_INTERNAL_ERROR, ctx.path(), e.getMessage(), e);
            ctx.status(500);
            ctx.contentType("application/json");
            ctx.result(gson.toJson(Map.of("error", "internal_error")));
        }
    }

    private void handlePartitionByVariance(Context ctx) {
        /*
        Log the start of the request (Events.REST_REQUEST_RECEIVED).

        Try:
        - Attempt to parse the 'threshold' query parameter. Default to 20.0 if not provided.
        - - Use a try-catch block with Double.parseDouble to validate the parameter
        - - Catch NumberFormatException
        - - - - If parsing fails, log a warning (Events.REST_VALIDATION_FAILED).
        - - - - return HTTP 400 (Bad Request) with simple JSON object: {"error", "invalid 'threshold' parameter"}

        - Get the snapshot of all aggregates from GatewayHandler
        - Use GatewayAnalyzer's partitionByVarianceStability() with threshold parameter to find the Map-type result
        - Convert the nested partition Map<String, List<AggregateRecord>>
            // to a final output Map<String, List<Map<String,Object>>>
            // by iterating over the lists and mapping each AggregateRecord to its Map representation (.toMap()).
            // Hint: use [forEach: k,v --> put: k, v.stream() --> map: record.toMap --> Collect]

        - Serialize the result Map to JSON and set the context result
        - Log the successful response (Events.REST_RESPONSE_SENT, status 200)

        Catch: Exception
        - On failure, log an internal error (Events.REST_INTERNAL_ERROR) and return HTTP 500
        - with a simple JSON error object: {"error": "internal_error"}.
         */
        logger.info("event={} path={}", Events.REST_REQUEST_RECEIVED, ctx.path());

        try {
            String thresholdParameter = ctx.queryParam("threshold");
            double threshold;
            try {
                threshold = thresholdParameter == null ? 20.0 : Double.parseDouble(thresholdParameter);
            } catch (NumberFormatException e) {
                logger.warn("event={} path={} parameter=threshold", Events.REST_VALIDATION_FAILED, ctx.path());
                ctx.status(400);
                ctx.contentType("application/json");
                ctx.result(gson.toJson(Map.of("error", "invalid 'threshold' parameter")));
                return;
            }

            Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();
            Map<String, List<AggregateRecord>> partitions =
                    GatewayAnalyzer.partitionByVarianceStability(aggregates, threshold);
            Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
            partitions.forEach((group, records) -> {
                List<Map<String, Object>> sensorMaps = records.stream()
                        .map(record -> record.toMap())
                        .collect(Collectors.toList());
                result.put(group, sensorMaps);
            });

            ctx.contentType("application/json");
            ctx.status(200).result(gson.toJson(result));
            logger.info("event={} path={} status={}", Events.REST_RESPONSE_SENT, ctx.path(), 200);
        } catch (Exception e) {
            logger.error("event={} path={} message={}", Events.REST_INTERNAL_ERROR, ctx.path(), e.getMessage(), e);
            ctx.status(500);
            ctx.contentType("application/json");
            ctx.result(gson.toJson(Map.of("error", "internal_error")));
        }
    }
}
