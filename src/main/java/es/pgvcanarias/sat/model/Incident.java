package es.pgvcanarias.sat.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import es.pgvcanarias.sat.model.IncidentStatus;

public class Incident {
    private int id;
    private String description;
    private LocalDateTime createdAt;
    private String createdBy;
    private IncidentStatus status;

    public Incident(int id, String description, String createdBy) {
        this.id = id;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.createdBy = createdBy;
        this.status = IncidentStatus.OPEN;
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCreatedBy() { return createdBy; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("ID:%d | %s | %s | %s | %s",
                id, status, createdBy,
                createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                description);
    }
}
