ALERTMESH - REAL-TIME EMERGENCY ALERT BROADCASTER
================================================

WHAT THIS PROJECT DOES
----------------------
AlertMesh is a small Java TCP socket-programming demonstration.
One computer runs the server. The administrator types an alert in
the server's Command Prompt. Every connected client displays it.

This version is receive-only for clients: only the server console
can broadcast alerts.

REQUIREMENTS
------------
1. Windows 10/11 (or a compatible system with Java).
2. Java Development Kit (JDK) 8 or newer.
   A JDK is required because it includes both java and javac.
3. For computers on the same network: allow Java through the firewall
   and make sure the computers can communicate with each other.

CHECK JAVA
----------
Open Command Prompt and run:

    java -version
    javac -version

Both commands should display a version. If 'javac' is not recognized,
install a JDK (not only a JRE), then close and reopen Command Prompt.

QUICK TEST ON ONE COMPUTER
--------------------------
1. Extract the ZIP file.
2. Open the extracted AlertMesh_Java folder.
3. Double-click START_SERVER.bat.
4. A server Command Prompt opens and says the server is running.
5. Double-click START_CLIENT_LOCAL.bat.
6. Double-click START_CLIENT_LOCAL.bat again to start a second client.
7. Click the server window, type:
       FIRE ALERT - Evacuate Block B immediately!
   Press Enter.
8. Both client windows should display the alert.
9. In the server window, type /clients to see the number of connected clients.
10. Type /quit to stop the server.

RUN USING COMMAND PROMPT
------------------------
Open Command Prompt in the extracted project folder.

Compile:
    javac -encoding UTF-8 AlertMeshServer.java
    javac -encoding UTF-8 AlertMeshClient.java

Start the server:
    java AlertMeshServer

Start a client in another Command Prompt:
    java AlertMeshClient 127.0.0.1 5000

Start more clients by opening more Command Prompt windows and
running the same client command.

TEST BETWEEN TWO COMPUTERS ON THE SAME WI-FI/LAN
------------------------------------------------
On the SERVER computer:
1. Open Command Prompt and run:
       ipconfig
2. Find the active Wi-Fi adapter's IPv4 Address, for example
       192.168.1.10
   Use your actual address, not this example.
3. Start AlertMeshServer using START_SERVER.bat.
4. If Windows Firewall asks, allow Java on Private networks only
   when you trust the network. Do not expose this test server to
   public networks or the internet.

On each CLIENT computer:
1. Copy/extract the project folder, or at least AlertMeshClient.java.
2. Make sure a JDK is installed.
3. Open Command Prompt in the folder.
4. Run:
       javac -encoding UTF-8 AlertMeshClient.java
       java AlertMeshClient 192.168.1.10 5000
   Replace 192.168.1.10 with the server computer's actual IPv4 address.

Both computers must be on a network that permits device-to-device
connections. Guest Wi-Fi networks may block this.

SERVER COMMANDS
---------------
/clients    Shows the current connected-client count.
/quit       Stops the server.
Any other line is broadcast as an emergency alert.

TROUBLESHOOTING
---------------
'javac is not recognized':
    Install a JDK, ensure its bin folder is on PATH, then reopen CMD.

'Address already in use' / port bind error:
    Another program may be using port 5000. Close it or run:
        java AlertMeshServer 5001
    Clients must then use port 5001:
        java AlertMeshClient 127.0.0.1 5001

'Connection refused':
    Start the server first. Confirm the IP and port are correct.

Client on another computer cannot connect:
    Check both devices are on the same reachable LAN, use the
    server's actual IPv4 address, and check Windows Firewall.
    Do not use 127.0.0.1 for a client on a different computer;
    127.0.0.1 always means the current computer.

IMPORTANT LIMITATIONS
--------------------
- This is an educational prototype, not a certified emergency system.
- It uses plain TCP and does not encrypt messages or authenticate admins.
- The server console is the admin interface; no separate GUI is included.
- TCP is a byte stream. This simple demonstration sends one line per
  alert; do not paste multi-line messages.
- Delivery is best-effort while clients remain connected. There is no
  persistent alert history or delivery acknowledgement.
- Do not use this prototype for real emergency response.

PROJECT FILES
-------------
AlertMeshServer.java           Server and broadcast logic
AlertMeshClient.java           Client receiver
START_SERVER.bat               Compile and launch server on Windows
START_CLIENT_LOCAL.bat         Compile and launch local test client
START_CLIENT_NETWORK.bat       Launch client using a server IP
README.txt                     This guide
