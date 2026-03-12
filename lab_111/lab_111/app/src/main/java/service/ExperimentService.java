package service;

import domain.Experiment;
import validation.ExperimentValidator;
import validation.ValidationException;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class ExperimentService {
    private final Map<Long, Experiment> experiments = new TreeMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Experiment create(String name, String description, String ownerUsername) throws ValidationException {
        Experiment experiment = new Experiment(name, description, ownerUsername);
        ExperimentValidator.validate(experiment);
        long id = idGenerator.getAndIncrement();
        experiment.setId(id);
        Instant now = Instant.now();
        experiment.setCreatedAt(now);
        experiment.setUpdatedAt(now);
        experiments.put(id, experiment);
        return experiment;
    }

    public Experiment get(long id) {
        return experiments.get(id);
    }

    public boolean exists(long id) {
        return experiments.containsKey(id);
    }

    public List<Experiment> listAll() {
        return new ArrayList<>(experiments.values());
    }

    public void update(long id, Map<String, String> fields) throws ValidationException {
        Experiment experiment = experiments.get(id);
        if (experiment == null) {
            throw new ValidationException("Эксперимент с id=" + id + " не найден");
        }
        // Создаём временную копию для валидации
        Experiment temp = new Experiment(experiment.getName(), experiment.getDescription(), experiment.getOwnerUsername());
        if (fields.containsKey("name")) {
            temp.setName(fields.get("name"));
        }
        if (fields.containsKey("description")) {
            temp.setDescription(fields.get("description"));
        }
        ExperimentValidator.validate(temp);
        // Применяем изменения к оригиналу
        experiment.setName(temp.getName());
        experiment.setDescription(temp.getDescription());
        experiment.setUpdatedAt(Instant.now());
    }

    public void delete(long id) {
        experiments.remove(id);
    }
}
