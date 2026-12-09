package gateway;

import model.AggregateRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class GatewayAnalyzerTest {

    @Test
    void testFindHighestAverageSensor() {
        AggregateRecord lowerAverage = new AggregateRecord("S1");
        lowerAverage.update(10.0);
        lowerAverage.update(20.0);
        lowerAverage.update(30.0);

        AggregateRecord highestAverage = new AggregateRecord("S2");
        highestAverage.update(40.0);
        highestAverage.update(50.0);

        AggregateRecord middleAverage = new AggregateRecord("S3");
        middleAverage.update(15.0);
        middleAverage.update(25.0);

        AggregateRecord result = GatewayAnalyzer.findHighestAverageSensor(
                List.of(lowerAverage, highestAverage, middleAverage)).orElseThrow();

        assertSame(highestAverage, result);
    }

    @Test
    void testGetActiveSensors() { 
        //threshold is 2
        AggregateRecord inactive = new AggregateRecord("S1");
        inactive.update(10.0);

        AggregateRecord activeAtThreshold = new AggregateRecord("S2");
        activeAtThreshold.update(10.0);
        activeAtThreshold.update(12.0);

        AggregateRecord activeAboveThreshold = new AggregateRecord("S3");
        activeAboveThreshold.update(10.0);
        activeAboveThreshold.update(12.0);
        activeAboveThreshold.update(14.0);

        List<AggregateRecord> result = GatewayAnalyzer.getActiveSensors(
                List.of(inactive, activeAtThreshold, activeAboveThreshold), 2);

        assertEquals(List.of(activeAtThreshold, activeAboveThreshold), result);
    }

    @Test
    void testGetSystemAverageReading() {
        AggregateRecord first = new AggregateRecord("S1");
        first.update(10.0);
        first.update(30.0);

        AggregateRecord second = new AggregateRecord("S2");
        second.update(20.0);
        second.update(40.0);
        second.update(60.0);

        AggregateRecord third = new AggregateRecord("S3");
        third.update(10.0);
        third.update(20.0);

        double result = GatewayAnalyzer.getSystemAverageReading(List.of(first, second, third));

        assertEquals(25.0, result, 0.000001);
    }

    @Test
    void testPartitionByVarianceStability() {
        AggregateRecord stable = new AggregateRecord("S1");
        stable.update(10.0);
        stable.update(14.0);

        AggregateRecord stableAtThreshold = new AggregateRecord("S2");
        stableAtThreshold.update(20.0);
        stableAtThreshold.update(25.0);

        AggregateRecord highVariance = new AggregateRecord("S3");
        highVariance.update(5.0);
        highVariance.update(15.0);

        Map<String, List<AggregateRecord>> result =
                GatewayAnalyzer.partitionByVarianceStability(
                        List.of(stable, stableAtThreshold, highVariance), 5.0);

        assertEquals(List.of(stable, stableAtThreshold), result.get("stable"));
        assertEquals(List.of(highVariance), result.get("high_variance"));
    }
}
