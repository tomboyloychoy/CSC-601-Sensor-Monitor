package gateway;

import org.junit.jupiter.api.Test;
import model.AggregateRecord;
import model.SensorData;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GatewayHandlerTest {
    @Test
    void testAggregateDataCreatesNewRecord() {
        SensorData data = new SensorData("S1", 25.0, System.currentTimeMillis());

        GatewayHandler.aggregateData(data);

        Map<String, AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();

        assertTrue(aggregates.containsKey("S1"));
    }

    @Test
    void testAggregateDataUpdatesExisting() {
        SensorData data = new SensorData("S1", 25.0, System.currentTimeMillis());
        int initialCount = GatewayHandler.getAggregatesSnapshot()
                .getOrDefault("S1", new AggregateRecord())
                .getCount();

        GatewayHandler.aggregateData(data);
        GatewayHandler.aggregateData(data);
        GatewayHandler.aggregateData(data);

        assertEquals(initialCount + 3, GatewayHandler.getAggregatesSnapshot().get("S1").getCount());
    }

    @Test
    void testGetAggregatesSnapshotUnmodifiable() {
        Map<String, AggregateRecord> snapshot = GatewayHandler.getAggregatesSnapshot();

        assertThrows(UnsupportedOperationException.class,() -> snapshot.put("S2", new AggregateRecord()));
    }
}
