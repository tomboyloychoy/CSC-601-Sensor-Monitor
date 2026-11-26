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
        AggregateRecord record = new AggregateRecord();
        record.update(10.0);
        assert(record.getCount() == 1);
    }

    @Test
    void testAverageComputation() {
        AggregateRecord record = new AggregateRecord();
        record.update(10.0);
        record.update(20.0);
        record.update(30.0);

        assertEquals(20.0, record.getAverage());
    }

    @Test
    void testMinMaxValues() {
        AggregateRecord record = new AggregateRecord();
        record.update(12.0);
        record.update(3.0);
        record.update(21.0);

        assertEquals(3.0, record.getMin());
        assertEquals(21.0, record.getMax());
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        AggregateRecord record = new AggregateRecord();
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
