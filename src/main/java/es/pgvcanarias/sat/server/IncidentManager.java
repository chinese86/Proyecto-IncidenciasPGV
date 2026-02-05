package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.model.Incident;
import es.pgvcanarias.sat.model.IncidentStatus;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.*;


public class IncidentManager {
    private final Map<Integer, Incident> incidents = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    // Métodos sincronizados para concurrencia
    public synchronized int createIncident(String user, String description) {
        int id = nextId.getAndIncrement();
        Incident inc = new Incident(id, description, user);
        incidents.put(id, inc);
        saveToFile(); // Para ampliación
        return id;
    }

    public synchronized List<Incident> listIncidents() {
        return new ArrayList<>(incidents.values());
    }

    public synchronized boolean editIncident(int id, String newDescription) {
        Incident inc = incidents.get(id);
        if (inc != null && inc.getStatus() == IncidentStatus.OPEN) {
            inc.setDescription(newDescription);
            saveToFile();
            return true;
        }
        return false;
    }

    public synchronized boolean closeIncident(int id) {
        Incident inc = incidents.get(id);
        if (inc != null) {
            inc.setStatus(IncidentStatus.CLOSED);
            saveToFile();
            return true;
        }
        return false;
    }

    // Persistencia básica (ampliación)
    private static final String DATA_FILE = "incidencias.json";
    public void loadFromFile() {
        // TODO: implementar con Gson (después)
    }

    private void saveToFile() {
        // TODO: implementar con Gson (después)
        System.out.println("Guardando " + incidents.size() + " incidencias...");
    }
}
