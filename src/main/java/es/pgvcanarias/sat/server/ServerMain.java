package es.pgvcanarias.sat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerMain {
    private static final int PORT = 5001;
    private static final int MAX_CLIENTS = 10;

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(MAX_CLIENTS);

        // Iniciar el servidor
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Servidor SAT escuchando en puerto " + PORT + " (máx " + MAX_CLIENTS + " clientes)");

            // mientras el servidor esté activo, aceptar conexiones entrantes
            while (true) {
                Socket clientSocket = serverSocket.accept(); // Espera a que un cliente se conecte
                ClientInfo clientInfo = new ClientInfo(clientSocket); // Crear un objeto para almacenar información del cliente
                IncidentManager incidentManager = new IncidentManager(); // Crear un nuevo gestor de incidentes para este cliente
                AuthService authService = new AuthService(); // Crear un nuevo servicio de autenticación para este cliente
                ClientHandler handler = new ClientHandler(clientSocket, clientInfo, incidentManager, authService); // Crear un nuevo manejador de cliente para procesar las solicitudes de este cliente
                executor.submit(handler);// Ejecutar el manejador de cliente en un hilo separado para permitir múltiples conexiones simultáneas
                System.out.println("Nueva conexión: " + clientInfo); // Imprimir información del cliente conectado
            }
        } catch (IOException e) {
            System.err.println("Error servidor: " + e.getMessage());
        }
    }
}
