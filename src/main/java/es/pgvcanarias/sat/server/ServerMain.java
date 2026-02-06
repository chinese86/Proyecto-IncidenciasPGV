package es.pgvcanarias.sat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerMain {
    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 10;

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(MAX_CLIENTS);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Servidor SAT escuchando en puerto " + PORT + " (máx " + MAX_CLIENTS + " clientes)");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientInfo clientInfo = new ClientInfo(clientSocket);
                IncidentManager incidentManager = new IncidentManager();
                AuthService authService = new AuthService();
                ClientHandler handler = new ClientHandler(clientSocket, clientInfo, incidentManager, authService);
                executor.submit(handler);
                System.out.println("Nueva conexión: " + clientInfo);
            }
        } catch (IOException e) {
            System.err.println("Error servidor: " + e.getMessage());
        }
    }
}
