package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.common.Role;
import es.pgvcanarias.sat.model.Incident;
import es.pgvcanarias.sat.model.User;
import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final ClientInfo clientInfo;
    private final IncidentManager incidentManager;
    private final AuthService authService;
    private BufferedReader in;
    private PrintWriter out;
    private User user = null;

    private static final List<ClientInfo> connectedClients = new CopyOnWriteArrayList<>();

    public ClientHandler(Socket clientSocket, ClientInfo clientInfo, IncidentManager incidentManager, AuthService authService) {
        this.clientSocket = clientSocket;
        this.clientInfo = clientInfo;
        this.incidentManager = incidentManager;
        this.authService = authService;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            synchronized (connectedClients) {
                connectedClients.add(clientInfo);
            }
            System.out.println(" [" + clientInfo + "] CONECTADO");

            String command;
            while ((command = in.readLine()) != null) {
                processCommand(command);
            }
        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void processCommand(String command) {
        System.out.println(" [" + clientInfo + "] → " + command);

        try {
            if (command.equals("SALIR")) {
                out.println("OK DESCONECTADO");
                return;
            }

            if (user == null) {
                if (command.startsWith("LOGIN ")) {
                    String[] parts = command.substring(6).split(" ", 2);
                    if (parts.length == 2) {
                        String username = parts[0];
                        String password = parts[1];
                        user = authService.login(username, password);
                        if (user != null) {
                            clientInfo.setUser(user);
                            out.println("OK LOGIN OK - Rol: " + user.getRole());
                            System.out.println("[" + clientInfo + "] AUTENTICADO (" + user.getRole() + ")");
                        } else {
                            out.println("ERROR Credenciales incorrectas");
                        }
                    } else {
                        out.println("ERROR Formato: LOGIN usuario contraseña");
                    }
                } else {
                    out.println("ERROR Debe hacer LOGIN primero");
                }
            } else {
                if (command.equals("CLIENTES") && user.getRole() == Role.ADMIN) {
                    out.println("OK " + connectedClients.size());
                    synchronized (connectedClients) {
                        for (ClientInfo c : connectedClients) {
                            out.println(c + (c.getUser() != null ? " (" + c.getUser().getRole() + ")" : ""));
                        }
                    }
                    out.println("END");
                } else if (command.equals("LISTAR")) {
                    List<Incident> incidents = incidentManager.getIncidents();
                    out.println("OK " + incidents.size());
                    for (Incident inc : incidents) {
                        out.println(String.format("ID:%d | %s | %s | Estado: %s | Usuario: %s",
                                inc.getId(),
                                inc.getDescription(),
                                inc.getDate(),
                                inc.getStatus(),
                                inc.getUser().getUsername()));
                    }
                    out.println("END");
                } else if (command.startsWith("ALTA ")) {
                    String description = command.substring(5).trim();
                    if (!description.isEmpty()) {
                        long incidentId = incidentManager.createIncident(user, description);
                        out.println("OK Incidencia creada con ID: " + incidentId);
                    } else {
                        out.println("ERROR Descripción vacía");
                    }
                } else if (command.startsWith("CERRAR ")) {
                    String idStr = command.substring(7).trim();
                    try {
                        long id = Long.parseLong(idStr);
                        if (incidentManager.closeIncident(id)) {
                            out.println("OK Incidencia " + id + " cerrada correctamente");
                            System.out.println("🔒 [" + clientInfo + "] INCIDENCIA CERRADA: " + id);
                        } else {
                            out.println("ERROR Incidencia no encontrada o ya está cerrada");
                        }
                    } catch (NumberFormatException e) {
                        out.println("ERROR ID de incidencia inválido");
                    }
                } else {
                    out.println("ERROR Comando desconocido o sin permisos");
                }
            }
        } catch (Exception e) {
            out.println("ERROR " + e.getMessage());
            System.err.println("Error processing: " + e.getMessage());
        }
    }

    private void cleanup() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null && !clientSocket.isClosed()) clientSocket.close();
            synchronized (connectedClients) {
                connectedClients.remove(clientInfo);
            }
            System.out.println(" [" + clientInfo + "] DESCONECTADO");
        } catch (IOException e) {
            System.err.println("Error cleanup: " + e.getMessage());
        }
    }
}
