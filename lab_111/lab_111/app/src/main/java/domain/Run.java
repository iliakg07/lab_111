package domain;

import java.time.Instant;

public class Run {
    private long id;
    private long experimentId;
    private String name;
    private String operatorName;
    private Instant createdAt;

    public Run(long experimentId, String name, String operatorName) {
        this.experimentId = experimentId;
        this.name = name;
        this.operatorName = operatorName;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getExperimentId() { return experimentId; }
    public void setExperimentId(long experimentId) { this.experimentId = experimentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
