package client;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that the SensorClient can serialize and send JSON data
 * and that retries occur correctly if the Gateway is unavailable.
 */
public class SensorClientTest {

    @Test
    @DisplayName("Client JSON Serialization Works")
    void testJsonSerialization() {
        /* TODO
        * Create SensorClient instance
        * Obtain localIP.
        * Check localIP is not-null
        * Check localIP is not empty (message: IP should be detected automatically)
        */
        SensorClient client = new SensorClient();
        String localIP = client.findLocalIPAddress();
        assertNotNull(localIP, "IP should be detected automatically");
        assertFalse(localIP.isEmpty(), "IP should be detected automatically");
    }

    @Test
    @DisplayName("Client retries connection on failure")
    void testRetryMechanism() {
        // Intentionally not starting the server
        // Expect no exception and max 3 retries before exiting
        /* TODO
        * Check that SensorClient main() does not throw exception while trying to connect
         */
        assertDoesNotThrow(() -> SensorClient.main(new String[]{}));
    }
}
