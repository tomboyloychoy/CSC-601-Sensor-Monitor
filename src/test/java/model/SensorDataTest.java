package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Implement these 5 required tests using TDD!
 *
 * Remember the TDD cycle:
 * 1. RED: Write failing test
 * 2. GREEN: Write minimal code to pass
 * 3. REFACTOR: Clean up code
 * 4. Repeat
 */
public class SensorDataTest {

    @Test
    void testValidData() {
        // Test that valid data creates object successfully
        // Example: new SensorData("S1", 25.0, 1000L)
        // Use assertNotNull, assertEquals to verify fields

        SensorData sensorData = new SensorData("S1", 25.0, 1000L);
        assertNotNull(sensorData);
        assertEquals("S1", sensorData.getSensorId());
        assertEquals(25.0, sensorData.getValue());
        assertEquals(1000L, sensorData.getTimestamp());
    }

    @Test
    void testNullSensorId() {
        // Test that null sensor ID throws IllegalArgumentException
        // Use: assertThrows(IllegalArgumentException.class, () -> ...)
        assertThrows(IllegalArgumentException.class, () -> new SensorData(null, 25.0, 1000L));
    }

    @Test
    void testNegativeValue() {
        // Test that negative value throws IllegalArgumentException
        // Example: new SensorData("S1", -5.0, 1000L)
        assertThrows(IllegalArgumentException.class, () -> new SensorData("S1", -5.0, 1000L));
    }

    @Test
    void testFutureTimestamp() {
        // Test that future timestamp throws IllegalArgumentException
        // Hint: long futureTime = System.currentTimeMillis() + 100000;
        assertThrows(IllegalArgumentException.class, () -> {
            long futureTime = System.currentTimeMillis() + 100000;
            new SensorData("S1", 25.0, futureTime);
        });
    }

    @Test
    void testBoundaryValue() {
        // Test boundary values (0 and 100)
        // Both should be ACCEPTED (valid)
        // Example: new SensorData("S1", 0.0, 1000L) - should work
        // Example: new SensorData("S1", 100.0, 1000L) - should work
        SensorData sensorData1 = new SensorData("S1", 0.0, 1000L);
        SensorData sensorData2 = new SensorData("S1", 100.0, 1000L);
        SensorData sensorData3 = new SensorData("S1", 50.0, 1000L);
        assertNotNull(sensorData1);
        assertNotNull(sensorData2);
        assertNotNull(sensorData3);
        assertThrows(IllegalArgumentException.class, () -> new SensorData("S1", 105.0, 1000L));
        // No need to test lower boundary because negative values are already tested in testNegativeValue()
    }
}
