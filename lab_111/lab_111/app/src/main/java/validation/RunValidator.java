package validation;

import domain.Run;
import service.ExperimentService;

public class RunValidator {
    public static void validate(Run run, ExperimentService experimentService) throws ValidationException {
        if (run.getName() == null || run.getName().trim().isEmpty()) {
            throw new ValidationException("name не может быть пустым");
        }
        if (run.getName().length() > 128) {
            throw new ValidationException("name слишком длинное (макс. 128)");
        }
        if (run.getOperatorName() == null || run.getOperatorName().trim().isEmpty()) {
            throw new ValidationException("operatorName не может быть пустым");
        }
        if (run.getOperatorName().length() > 64) {
            throw new ValidationException("operatorName слишком длинное (макс. 64)");
        }
        if (!experimentService.exists(run.getExperimentId())) {
            throw new ValidationException("experiment с id=" + run.getExperimentId() + " не найден");
        }
    }
}