
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;


public class AlertMeshServer {

    private static final int DEFAULT_PORT = 5000;

    private static final Set<ClientHandler> CLIENTS =
            ConcurrentHashMap.newKeySet();

    private static final AtomicInteger CLIENT_IDS =
            new AtomicInteger(1);

    public static void main(String[] args) {

        int port = DEFAULT_PORT;

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);

                if (port < 1 || port > 65535) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {
                System.out.println(
                        "Invalid port. Use a number from 1 to 65535."
                );
                return;
            }
        }

        System.out.println("======================================");
        System.out.println("          ALERTMESH SERVER");
        System.out.println("======================================");

        System.out.println("Starting server on TCP port " + port + "...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server is running.");
            System.out.println("Waiting for clients to connect...");
            System.out.println();
            System.out.println("Type an alert and press Enter to broadcast.");
            System.out.println("Commands:");
            System.out.println("/clients - Show connected clients");
            System.out.println("/quit    - Stop the server");
            System.out.println("--------------------------------------");

            Thread consoleThread = new Thread(
                    AlertMeshServer::readAdminCommands,
                    "admin-console"
            );  

            consoleThread.setDaemon(true);
            consoleThread.start();

            while (!serverSocket.isClosed()) {

                try {
                    Socket socket = serverSocket.accept();

                    socket.setKeepAlive(true);
                    socket.setTcpNoDelay(true);

                    int id = CLIENT_IDS.getAndIncrement();

                    
                    ClientHandler handler =
                            new ClientHandler(socket, id);

                    CLIENTS.add(handler);

                    handler.start();

                    System.out.println(
                            "[CONNECTED] Client " + id
                            + " from "
                            + socket.getInetAddress().getHostAddress()
                            + ". Total clients: " + CLIENTS.size()
                    );

                    broadcast(
                            "SYSTEM: A new client has connected. "
                            + "Connected clients: " + CLIENTS.size()
                    );

                } catch (IOException ex) {

                    if (serverSocket.isClosed()) {
                        break;
                    }

                    System.out.println(
                            "Connection error: " + ex.getMessage()
                    );
                }
            }

        } catch (IOException ex) {

            System.out.println(
                    "Could not start server: " + ex.getMessage()
            );

            System.out.println(
                    "Check whether another program is using port " + port + "."
            );
        }

        
        for (ClientHandler client : CLIENTS) {
            client.closeConnection();
        }

        System.out.println("AlertMesh server stopped.");
    }

    
    private static void readAdminCommands() {

        try (BufferedReader console = new BufferedReader(
                new InputStreamReader(
                        System.in,
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = console.readLine()) != null) {

                String message = line.trim();

                if (message.isEmpty()) {
                    continue;
                }

                if (message.equalsIgnoreCase("/clients")) {

                    System.out.println(
                            "[INFO] Connected clients: " + CLIENTS.size()
                    );

                } else if (message.equalsIgnoreCase("/quit")) {

                    System.out.println("Shutting down AlertMesh...");
                    System.exit(0);

                } else {

                    String alert = "EMERGENCY ALERT: " + message;

                    broadcast(alert);

                    System.out.println(
                            "[BROADCAST] " + message
                    );
                }
            }

        } catch (IOException ex) {

            System.out.println(
                    "Admin console error: " + ex.getMessage()
            );
        }
    }

    
    private static void broadcast(String message) {

        for (ClientHandler client : CLIENTS) {

            if (!client.sendMessage(message)) {

                System.out.println(
                        "[WARNING] Removing disconnected " + client
                );

                client.closeConnection();
            }
        }
    }

   
    private static class ClientHandler extends Thread {

        private final Socket socket;
        private final int id;
        private final PrintWriter output;

        ClientHandler(Socket socket, int id) throws IOException {

            super("client-handler-" + id);

            this.socket = socket;
            this.id = id;

            // Important: initialize output before adding
            // this handler to the CLIENTS collection.
            this.output = new PrintWriter(
                    socket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );
        }

        @Override
        public void run() {

            try {

                output.println(
                        "SYSTEM: Connected to AlertMesh. "
                        + "You will receive emergency alerts here."
                );

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

               
                while (input.readLine() != null) {
                    // Clients are receive-only in this version.
                }

            } catch (IOException ex) {

                System.out.println(
                        "[DISCONNECTED] Client " + id
                );

            } finally {

                closeConnection();
            }
        }

        synchronized boolean sendMessage(String message) {

            if (socket.isClosed()) {
                return false;
            }

            output.println(message);

            return !output.checkError();
        }

        void closeConnection() {

            CLIENTS.remove(this);

            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }

        @Override
        public String toString() {

            return "Client " + id;
        }
    }
}
