package domain;

import java.time.Instant;

public class RunResult {
    private long id;
    private long runId;
    private MeasurementParam param;
    private double value;
    private String unit;
    private String comment;
    private Instant createdAt;

    public RunResult(long runId, MeasurementParam param, double value, String unit, String comment) {
        this.runId = runId;
        this.param = param;
        this.value = value;
        this.unit = unit;
        this.comment = comment;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRunId() { return runId; }
    public void setRunId(long runId) { this.runId = runId; }

    public MeasurementParam getParam() { return param; }
    public void setParam(MeasurementParam param) { this.param = param; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
