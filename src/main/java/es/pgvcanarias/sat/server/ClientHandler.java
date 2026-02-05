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
    private final List<ClientInfo> connectedClients;
    private User currentUser;
    private BufferedReader in;
    private PrintWriter out;

    public ClientHandler(Socket clientSocket, ClientInfo clientInfo,
                         IncidentManager incidentManager, AuthService authService,
                         List<ClientInfo> connectedClients) {
        this.clientSocket = clientSocket;
        this.clientInfo = clientInfo;
        this.incidentManager = incidentManager;
        this.authService = authService;
        this.connectedClients = connectedClients;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            connectedClients.add(clientInfo);
            System.out.println("Cliente conectado: " + clientInfo);

            // Bucle principal: procesar comandos
            String line;
            while ((line = in.readLine()) != null) {
                processCommand(line.trim().toUpperCase());
                if ("SALIR".equals(line.trim().toUpperCase())) {
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Error cliente " + clientInfo + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void processCommand(String commandLine) {
        String[] parts = commandLine.split("\\s+", 2);
        String command = parts[0];

        switch (command) {
            case "LOGIN":
                handleLogin(parts.length > 1 ? parts[1] : "");
                break;

            case "ALTA":
                if (currentUser != null) handleAlta(parts.length > 1 ? parts[1] : "");
                else sendError("DEBE AUTENTICARSE PRIMERO");
                break;

            case "LISTAR":
                if (currentUser != null) handleListar();
                else sendError("DEBE AUTENTICARSE PRIMERO");
                break;

            case "CLIENTES":
                if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
                    handleClientes();
                } else {
                    sendError("PERMISO DENEGADO");
                }
                break;

            case "SALIR":
                sendOk("Adiós");
                break;

            default:
                sendError("COMANDO DESCONOCIDO: " + command);
        }
    }

    private void handleLogin(String credentials) {
        String[] cred = credentials.split("\\s+", 2);
        if (cred.length != 2) {
            sendError("FORMATO: LOGIN usuario contraseña");
            return;
        }

        User user = authService.authenticate(cred[0], cred[1]);
        if (user != null) {
            this.currentUser = user;
            clientInfo.user = user;
            clientInfo.role = user.getRole();
            sendOk("LOGIN OK - Rol: " + user.getRole());
        } else {
            sendError("USUARIO O CONTRASEÑA INCORRECTOS");
        }
    }

    private void handleAlta(String description) {
        if (description.isEmpty()) {
            sendError("DESCRIPCION OBLIGATORIA");
            return;
        }
        int id = incidentManager.createIncident(currentUser.getUsername(), description);
        sendOk("INCIDENCIA CREADA ID: " + id);
    }

    private void handleListar() {
        List<Incident> incidents = incidentManager.listIncidents();
        out.println("OK " + incidents.size());
        for (Incident inc : incidents) {
            out.println(inc.toString());
        }
        out.println("END");
    }

    private void handleClientes() {
        out.println("OK " + connectedClients.size());
        for (ClientInfo c : connectedClients) {
            out.println(c.toString());
        }
        out.println("END");
    }

    private void sendOk(String message) {
        out.println("OK " + message);
    }

    private void sendError(String message) {
        out.println("ERROR " + message);
    }

    private void cleanup() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null) clientSocket.close();
            connectedClients.remove(clientInfo);
            System.out.println("Cliente desconectado: " + clientInfo);
        } catch (IOException e) {
            System.err.println("Error cleanup: " + e.getMessage());
        }
    }
}
