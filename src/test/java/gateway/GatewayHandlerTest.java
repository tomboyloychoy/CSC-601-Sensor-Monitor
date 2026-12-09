package gateway;

import org.junit.jupiter.api.Test;
import model.AggregateRecord;
import model.SensorData;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GatewayHandlerTest {
    @Test
    void testAggregateDataCreatesNewRecord() {
        String sensorId = "S1_CREATE";
        SensorData data = new SensorData(sensorId, 25.0, System.currentTimeMillis());

        GatewayHandler.aggregateData(data);

        Collection<AggregateRecord> aggregates = GatewayHandler.getAggregatesSnapshot();

        assertTrue(aggregates.stream()
                .anyMatch(record -> record.getSensorId().equals(sensorId)));
    }

    @Test
    void testAggregateDataUpdatesExisting() {
        String sensorId = "S1_UPDATE";
        SensorData data = new SensorData(sensorId, 25.0, System.currentTimeMillis());
        int initialCount = GatewayHandler.getAggregatesSnapshot()
                .stream()
                .filter(record -> record.getSensorId().equals(sensorId))
                .mapToInt(record -> record.getCount())
                .findFirst()
                .orElse(0);

        GatewayHandler.aggregateData(data);
        GatewayHandler.aggregateData(data);
        GatewayHandler.aggregateData(data);

        AggregateRecord updatedRecord = GatewayHandler.getAggregatesSnapshot().stream()
                .filter(record -> record.getSensorId().equals(sensorId))
                .findFirst()
                .orElseThrow();

        assertEquals(initialCount + 3, updatedRecord.getCount());
    }

    @Test
    void testGetAggregatesSnapshotUnmodifiable() {
        Collection<AggregateRecord> snapshot = GatewayHandler.getAggregatesSnapshot();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new AggregateRecord("S1_SNAPSHOT")));
    }
}
