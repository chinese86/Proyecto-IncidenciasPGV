package es.pgvcanarias.sat.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class Incident {
    private static final AtomicLong idGenerator = new AtomicLong(1);

    private final long id;
    private final User user;
    private final String description;
    private IncidentStatus status;
    private final String date;

    public Incident(long id, IncidentStatus status, User user, String date, String description) {
        this.id = id;
        this.status = status;
        this.user = user;
        this.date = date;
        this.description = description;
    }




    // GETTERS
    public long getId() { return id; }
    public User getUser() { return user; }
    public String getDescription() { return description; }
    public IncidentStatus getStatus() { return status; }
    public String getDate() { return date; }

    public void setStatus(IncidentStatus status) { this.status = status; }
}
