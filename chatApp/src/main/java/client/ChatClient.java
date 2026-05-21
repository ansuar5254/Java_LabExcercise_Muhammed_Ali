package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Connecting to Chat Server at " + SERVER_HOST + ":" + SERVER_PORT + "...");
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            System.out.println("Connected to Server!");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));

            if (!handleAuthentication(consoleReader, in, out)) {
                System.out.println("Authentication failed. Exiting...");
                return;
            }

            // Start thread to listen for broadcast messages
            Thread receiveThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n" + serverMessage);
                        System.out.print("You: ");
                    }
                } catch (IOException e) {
                    System.out.println("\nConnection to server lost: " + e.getMessage());
                } finally {
                    System.exit(0);
                }
            });
            receiveThread.start();

            // Main loop to send messages
            String consoleInput;
            System.out.print("You: ");
            while ((consoleInput = consoleReader.readLine()) != null) {
                if ("exit".equalsIgnoreCase(consoleInput.trim())) {
                    out.println("exit");
                    break;
                }
                out.println(consoleInput);
                System.out.print("You: ");
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    private static boolean handleAuthentication(BufferedReader console, BufferedReader in, PrintWriter out) throws IOException {
        while (true) {
            System.out.println("\n=== CHAT APPLICATION ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String option = console.readLine();

            if (option == null || option.trim().equals("3")) {
                return false;
            }

            String command;
            if (option.trim().equals("1")) {
                command = "LOGIN";
            } else if (option.trim().equals("2")) {
                command = "REGISTER";
            } else {
                System.out.println("Invalid option. Please choose 1, 2, or 3.");
                continue;
            }

            System.out.print("Enter username: ");
            String username = console.readLine();
            System.out.print("Enter password: ");
            String password = console.readLine();

            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                System.out.println("Username and password cannot be empty.");
                continue;
            }

            // Send authentication request
            out.println(command + " " + username.trim() + " " + password.trim());

            // Read response
            String response = in.readLine();
            if (response == null) {
                System.out.println("Server closed connection.");
                return false;
            }

            if (response.startsWith("AUTH_SUCCESS")) {
                System.out.println(response.substring(12).trim());
                return true;
            } else if (response.startsWith("AUTH_FAILED")) {
                System.out.println("Error: " + response.substring(11).trim());
            } else {
                System.out.println("Unexpected server response: " + response);
            }
        }
    }
}
