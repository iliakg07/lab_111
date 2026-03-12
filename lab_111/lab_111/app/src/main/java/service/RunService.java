package service;

import domain.Run;
import validation.RunValidator;
import validation.ValidationException;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class RunService {
    private final Map<Long, Run> runs = new TreeMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final ExperimentService experimentService;

    public RunService(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    public Run create(long experimentId, String name, String operatorName) throws ValidationException {
        Run run = new Run(experimentId, name, operatorName);
        RunValidator.validate(run, experimentService);
        long id = idGenerator.getAndIncrement();
        run.setId(id);
        run.setCreatedAt(Instant.now());
        runs.put(id, run);
        return run;
    }

    public Run get(long id) {
        return runs.get(id);
    }

    public boolean exists(long id) {
        return runs.containsKey(id);
    }

    public List<Run> listByExperiment(long experimentId) {
        return runs.values().stream()
                .filter(r -> r.getExperimentId() == experimentId)
                .collect(Collectors.toList());
    }

    public List<Run> listAll() {
        return new ArrayList<>(runs.values());
    }
}