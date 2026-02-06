package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.model.Incident;
import es.pgvcanarias.sat.model.User;
import es.pgvcanarias.sat.model.IncidentStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class IncidentManager {
    private final ConcurrentHashMap<Long, Incident> incidents = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public long createIncident(User user, String description) {
        long id = idGenerator.getAndIncrement();
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Incident inc = new Incident(id, IncidentStatus.OPEN, user, date, description);  // ← 5 PARAMS
        incidents.put(id, inc);
        return id;
    }

    public List<Incident> getIncidents() {  // ← PUBLIC Y List<Incident>
        return new ArrayList<>(incidents.values());
    }
}
