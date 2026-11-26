package gateway;

import org.junit.jupiter.api.*;
import java.io.*;
import java.net.Socket;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the basic behavior of the GatewayServer.
 * Ensure that it accepts connections and responds correctly.
 */
public class GatewayServerTest {

    @Test
    @DisplayName("Gateway accepts connection and responds to client")
    void testGatewayConnectionResponse() throws Exception {
        // Start the server in a separate thread
        new Thread(() -> GatewayServer.main(new String[]{})).start();
        Thread.sleep(500); // Allow time for server startup

        try (Socket socket = new Socket("127.0.0.1", 9090);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String json = "{\"sensorId\":\"S1\",\"value\":25.0,\"timestamp\":1000}";
            out.println(json);

            String response = in.readLine();
            assertEquals("OK", response, "Gateway should respond with OK");
        }
    }
}
