package model;

import org.junit.jupiter.api.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AggregateRecordTest {
    @Test 
    void testUpdateIncrementsCount() {
        AggregateRecord record = new AggregateRecord("S1");
        record.update(10.0);
        assertEquals(1, record.getCount());
    }

    @Test
    void testAverageComputation() {
        AggregateRecord record = new AggregateRecord("S2");
        record.update(10.0);
        record.update(20.0);
        record.update(30.0);

        assertEquals(20.0, record.getAverage(), 0.000001);
    }

    @Test
    void testMinMaxValues() {
        AggregateRecord record = new AggregateRecord("S3");
        record.update(12.0);
        record.update(3.0);
        record.update(21.0);

        assertEquals(3.0, record.getMin(), 0.000001);
        assertEquals(21.0, record.getMax(), 0.000001);
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        AggregateRecord record = new AggregateRecord("S4");
        ExecutorService executor = Executors.newFixedThreadPool(8);

        try {
            for (int i = 0; i < 1000; i++) {
                executor.execute(() -> record.update(1.0));
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }

        assertEquals(1000, record.getCount());
    }
}
