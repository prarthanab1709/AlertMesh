import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * AlertMesh client: connects to the server and displays incoming alerts.
 */
public class AlertMeshClient {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 5000;

    public static void main(String[] args) {
        String host = args.length >= 1 ? args[0] : DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
                if (port < 1 || port > 65535) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid port. Use a number from 1 to 65535.");
                return;
            }
        }

        System.out.println("======================================");
        System.out.println("       ALERTMESH - CLIENT");
        System.out.println("======================================");
        System.out.println("Connecting to " + host + ":" + port + "...");

        try (Socket socket = new Socket(host, port);
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            System.out.println("Connected successfully.");
            System.out.println("Waiting for emergency alerts. Keep this window open.");
            System.out.println("--------------------------------------");

            String message;
            while ((message = input.readLine()) != null) {
                if (message.startsWith("EMERGENCY ALERT:")) {
                    System.out.println();
                    System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                    System.out.println(message);
                    System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                    System.out.println();
                } else {
                    System.out.println(message);
                }
            }

            System.out.println("The server closed the connection.");
        } catch (IOException ex) {
            System.out.println("Could not connect to AlertMesh server.");
            System.out.println("Details: " + ex.getMessage());
            System.out.println();
            System.out.println("Check that:");
            System.out.println("1. The server is running.");
            System.out.println("2. The IP address and port are correct.");
            System.out.println("3. The firewall allows the Java program.");
        }
    }
}
