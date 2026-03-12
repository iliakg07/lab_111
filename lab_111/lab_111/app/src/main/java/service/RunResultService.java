package service;

import domain.MeasurementParam;
import domain.Run;
import domain.RunResult;
import validation.RunResultValidator;
import validation.ValidationException;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class RunResultService {
    private final Map<Long, RunResult> results = new TreeMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final RunService runService;

    public RunResultService(RunService runService) {
        this.runService = runService;
    }

    public RunResult create(long runId, MeasurementParam param, double value, String unit, String comment) throws ValidationException {
        RunResult result = new RunResult(runId, param, value, unit, comment);
        RunResultValidator.validate(result, runService);
        long id = idGenerator.getAndIncrement();
        result.setId(id);
        result.setCreatedAt(Instant.now());
        results.put(id, result);
        return result;
    }

    public List<RunResult> listByRun(long runId) {
        return results.values().stream()
                .filter(r -> r.getRunId() == runId)
                .collect(Collectors.toList());
    }

    public List<RunResult> listByExperiment(long experimentId) {
        List<Run> runs = runService.listByExperiment(experimentId);
        Set<Long> runIds = runs.stream().map(Run::getId).collect(Collectors.toSet());
        return results.values().stream()
                .filter(r -> runIds.contains(r.getRunId()))
                .collect(Collectors.toList());
    }

    public Map<MeasurementParam, Stats> getStatsForExperiment(long experimentId) {
        List<RunResult> expResults = listByExperiment(experimentId);
        Map<MeasurementParam, List<Double>> grouped = expResults.stream()
                .collect(Collectors.groupingBy(
                        RunResult::getParam,
                        Collectors.mapping(RunResult::getValue, Collectors.toList())
                ));
        Map<MeasurementParam, Stats> statsMap = new HashMap<>();
        for (Map.Entry<MeasurementParam, List<Double>> entry : grouped.entrySet()) {
            List<Double> values = entry.getValue();
            DoubleSummaryStatistics summary = values.stream().mapToDouble(Double::doubleValue).summaryStatistics();
            statsMap.put(entry.getKey(), new Stats(
                    summary.getCount(),
                    summary.getMin(),
                    summary.getMax(),
                    summary.getAverage()
            ));
        }
        return statsMap;
    }

    public static class Stats {
        private final long count;
        private final double min;
        private final double max;
        private final double avg;

        public Stats(long count, double min, double max, double avg) {
            this.count = count;
            this.min = min;
            this.max = max;
            this.avg = avg;
        }

        public long getCount() { return count; }
        public double getMin() { return min; }
        public double getMax() { return max; }
        public double getAvg() { return avg; }
    }
}
