package client;

public class MultiClientLauncher {
    public static void main(String[] args) {
    int simClientCount = 5;
    int numReadings = 5;
    int maxDelaySecs = 1;
    // TODO:
    // Use for-loop to run N-times for number of sensor-clients
    // Create sensorID as ("SENSOR-" + i) with dynamic name of simulated sensors
    // Create new Thread() for the following tasks:
    // Create new SensorClient instance
    // Call sensorClientSimulator() with numReadings and maxDelaySecs
    // Give thread-name as (“Sim-”+sensorId)
    // Start the thread

    for (int i = 1; i <= simClientCount; i++){
        String sensorId = "SENSOR-" + i;
        Thread simClientThread = new Thread(() -> {
            SensorClient client = new SensorClient(sensorId);
            client.sensorClientSimulator(numReadings, maxDelaySecs);
        }, "Sim-" + sensorId);
        simClientThread.start();
    }
    System.out.println("Started " + simClientCount + " simulation clients");
    }
}
