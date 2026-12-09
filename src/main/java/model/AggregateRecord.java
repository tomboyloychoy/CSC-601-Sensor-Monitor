package model;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;

public class AggregateRecord {
    private final AtomicInteger count = new AtomicInteger(0);
    private final DoubleAdder sum = new DoubleAdder();

    private volatile double min = Double.MAX_VALUE;
    private volatile double max = Double.MIN_VALUE;

    private final String sensorId;

    public AggregateRecord(String sensorId) {
        this.sensorId = Objects.requireNonNull(sensorId);
    }

    public String getSensorId() {
        return sensorId;
    }

    public double getSum() {
        return sum.sum();
    }

    public void update(double value) {
        // perform atomic increment for count
        count.incrementAndGet();

        // perform atomic add of value to sum
        sum.add(value);

        // reevaluate min and max with Math.min() and Math.max()
        min = Math.min(min, value);
        max = Math.max(max, value);        
    }

    public int getCount() { 
        return count.get();
        }
    public double getAverage() { 
        
        int currentCount = count.get();
        if (currentCount == 0) {
            return 0.0; // Avoid division by zero
        }
        return sum.sum() / currentCount;
    }
    public double getMin() { 
        return min;
    }
    public double getMax() { 
        return max;
    }

    @Override
    public String toString() {
        return "AggregateRecord{" +
            "sensorId='" + sensorId + '\'' +
            ", count=" + getCount() +
            ", sum=" + getSum() +
            ", min=" + getMin() +
            ", max=" + getMax() +
            ", avg=" + getAverage() +
            '}';
    }

        /**
     * Converts this AggregateRecord into a simple Map for JSON serialization.
     * This is necessary to correctly extract values from internal concurrency
     * objects (DoubleAdder, AtomicInteger) and include calculated fields (average).
     * * @return A map containing all relevant aggregate data fields.
     */
    public Map<String,Object> toMap() {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("sensorId", this.getSensorId());
        m.put("count", this.getCount());
        m.put("sum", this.getSum());
        m.put("min", this.getMin());
        m.put("max", this.getMax());
        m.put("average", this.getAverage());
        return m;
    }
}
