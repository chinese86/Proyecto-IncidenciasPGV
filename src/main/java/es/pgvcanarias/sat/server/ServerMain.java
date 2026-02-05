package es.pgvcanarias.sat.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;


public class ServerMain {
    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 10;

    private final IncidentManager incidentManager = new IncidentManager();
    private final AuthService authService = new AuthService();
    private final List<ClientInfo> connectedClients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        new ServerMain().startServer();
    }

    private void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("🚀 Servidor SAT escuchando en puerto " + PORT + " (máx " + MAX_CLIENTS + " clientes)");

            while (true) {
                Socket clientSocket = serverSocket.accept();

                // Control de límite de clientes
                if (connectedClients.size() >= MAX_CLIENTS) {
                    sendMessage(clientSocket, "ERROR: LIMITE DE CLIENTES SUPERADO");
                    clientSocket.close();
                    continue;
                }

                ClientInfo clientInfo = new ClientInfo(
                        clientSocket.getInetAddress().getHostAddress(),
                        clientSocket.getPort()
                );

                // Crear hilo para el cliente
                Thread clientThread = new Thread(new ClientHandler(
                        clientSocket, clientInfo, incidentManager, authService, connectedClients
                ));
                clientThread.start();
            }
        } catch (IOException e) {
            System.err.println("Error servidor: " + e.getMessage());
        }
    }

    private void sendMessage(Socket socket, String message) throws IOException {
        try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(message);
        }
    }
}
