package desktop.client;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Slf4j
public class Client {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private String password;
    private String serverAddress;
    private int port;
    private boolean connected = false;
    private boolean reconnecting = false;


    private Consumer<String> onMessageReceived;
    private Consumer<String> onSystemMessage;
    private Consumer<List<String>> onUserListUpdated;
    private Consumer<List<String>> onAllUsersListUpdated;
    private Consumer<Boolean> onConnectionStatusChanged;
    private Consumer<String> onMessageSent;

    private BiConsumer<String, Boolean> onUserStatusChanged;

    public Client(String serverAddress, int port, String username, String password) {
        this.serverAddress = serverAddress;
        this.port = port;
        this.username = username;
        this.password = password;
        connect();
    }

    public Client(String serverAddress, int port, String username, String password,
                  Consumer<String> onMessageReceived,
                  Consumer<String> onSystemMessage,
                  Consumer<List<String>> onUserListUpdated,
                  Consumer<List<String>> onAllUsersListUpdated,
                  Consumer<Boolean> onConnectionStatusChanged,
                  Consumer<String> onMessageSent,
                  BiConsumer<String, Boolean> onUserStatusChanged) {

        this.serverAddress = serverAddress;
        this.port = port;
        this.username = username;
        this.password = password;

        this.onMessageReceived = onMessageReceived;
        this.onSystemMessage = onSystemMessage;
        this.onUserListUpdated = onUserListUpdated;
        this.onAllUsersListUpdated = onAllUsersListUpdated;
        this.onConnectionStatusChanged = onConnectionStatusChanged;
        this.onMessageSent = onMessageSent;

        this.onUserStatusChanged = onUserStatusChanged;

        connect();
    }


    public void setOnMessageReceived(Consumer<String> callback) {
        this.onMessageReceived = callback;
    }

    public void setOnSystemMessage(Consumer<String> callback) {
        this.onSystemMessage = callback;
    }

    public void setOnUserListUpdated(Consumer<List<String>> callback) {
        this.onUserListUpdated = callback;
    }

    public void setOnAllUsersListUpdated(Consumer<List<String>> callback) {
        this.onAllUsersListUpdated = callback;
    }

    public void setOnConnectionStatusChanged(Consumer<Boolean> callback) {
        this.onConnectionStatusChanged = callback;
    }

    public void setOnMessageSent(Consumer<String> callback) {
        this.onMessageSent = callback;
    }

    public void setOnUserStatusChanged(BiConsumer<String, Boolean> callback) {
        this.onUserStatusChanged = callback;
    }

    private void connect() {

        log.info("Connecting to {}:{}", serverAddress, port);

        try {
            socket = new Socket(serverAddress, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("AUTH:" + username + ":" + password);

            String response = in.readLine();
            if (response != null && response.equals("AUTH_SUCCESS")) {
                connected = true;
                if (onConnectionStatusChanged != null) {
                    onConnectionStatusChanged.accept(true);
                }
                startListening();
            } else {
                connected = false;
                throw new Exception("Authentication failed");
            }

        } catch (Exception e) {
            connected = false;
            if (onSystemMessage != null) {
                onSystemMessage.accept("Failed to connect: " + e.getMessage());
            }
        }

    }


    private void startListening() {

        new Thread(() -> {

            try {

                String message;

                while ((message = in.readLine()) != null) {

                    if (message.startsWith("MSG:")) {
                        String msgContent = message.substring(4);
                        if (!msgContent.startsWith(username + ": ") && onMessageReceived != null) {
                            onMessageReceived.accept(msgContent);
                        }

                    } else if (message.startsWith("SYS:")) {
                        if (onSystemMessage != null) {
                            onSystemMessage.accept(message.substring(4));
                        }
                    } else if (message.startsWith("USER_LIST:")) {

                        String usersStr = message.substring(10);
                        List<String> users = usersStr.isEmpty() ? new ArrayList<>() : Arrays.asList(usersStr.split(","));
                        if (onUserListUpdated != null) {
                            onUserListUpdated.accept(users);
                        }

                    } else if (message.startsWith("ALL_USERS:")) {
                        String usersStr = message.substring(10);
                        List<String> allUsers = usersStr.isEmpty() ? new ArrayList<>() : Arrays.asList(usersStr.split(","));
                        if (onAllUsersListUpdated != null) {
                            onAllUsersListUpdated.accept(allUsers);
                        }
                    } else if (message.startsWith("STATUS:")) {
                        String statusStr = message.substring(7);
                        String[] parts = statusStr.split(":");
                        if (parts.length == 2) {
                            String user = parts[0];
                            boolean isOnline = "online".equals(parts[1]);
                            System.out.println("=== Client received STATUS: " + user + " is " + (isOnline ? "online" : "offline"));
                            if (onUserStatusChanged != null) {
                                onUserStatusChanged.accept(user, isOnline);
                            } else {
                                System.out.println("=== onUserStatusChanged is NULL!");
                            }
                        }
                    }
                }

            } catch (IOException e) {
                if (connected) {
                    connected = false;
                    if (onConnectionStatusChanged != null) {
                        onConnectionStatusChanged.accept(false);
                    }
                    if (onSystemMessage != null) {
                        onSystemMessage.accept("Disconnected from server");
                    }
                    startReconnectionAttempts();
                }
            }
        }).start();
    }


    public void sendMessage(String message) {
        if (out != null && connected && !message.trim().isEmpty()) {
            out.println(message);
            if (onMessageSent != null) {
                onMessageSent.accept(message);
            }
        } else if (!connected && onSystemMessage != null) {
            onSystemMessage.accept("Cannot send message: not connected to server");
        }
    }


    public void requestAllUsers() {
        if (out != null && connected) {
            out.println("GET_ALL_USERS");
        }
    }

    public void reconnect() {
        if (reconnecting) return;

        new Thread(() -> {
            reconnecting = true;
            if (onSystemMessage != null) {
                onSystemMessage.accept("Attempting to reconnect...");
            }

            int attempts = 0;
            int maxAttempts = 10;

            while (!connected && attempts < maxAttempts) {
                try {
                    attempts++;
                    if (onSystemMessage != null) {
                        onSystemMessage.accept("Reconnection attempt " + attempts + " of " + maxAttempts);
                    }

                    closeResources();
                    connect();

                    if (connected) {
                        if (onSystemMessage != null) {
                            onSystemMessage.accept("Reconnected successfully!");
                        }
                        reconnecting = false;
                        break;
                    }

                } catch (Exception e) {
                    if (onSystemMessage != null) {
                        onSystemMessage.accept("Reconnection failed: " + e.getMessage());
                    }
                }

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    break;
                }
            }

            if (!connected && onSystemMessage != null) {
                onSystemMessage.accept("Failed to reconnect after " + maxAttempts + " attempts");
                reconnecting = false;
            }
        }).start();
    }


    private void startReconnectionAttempts() {
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                reconnect();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }


    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            log.error("Error closing resources", e);
        }
    }


    public void disconnect() {
        connected = false;
        reconnecting = false;
        try {
            if (out != null) out.println("LOGOUT");
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public boolean isConnected() {
        return connected;
    }

    public String getUsername() {
        return username;
    }

}