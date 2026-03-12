package validation;

import domain.Experiment;

public class ExperimentValidator {
    public static void validate(Experiment experiment) throws ValidationException {
        if (experiment.getName() == null || experiment.getName().trim().isEmpty()) {
            throw new ValidationException("name не может быть пустым");
        }
        if (experiment.getName().length() > 128) {
            throw new ValidationException("name слишком длинное (макс. 128)");
        }
        if (experiment.getDescription() != null && experiment.getDescription().length() > 512) {
            throw new ValidationException("description слишком длинное (макс. 512)");
        }
        if (experiment.getOwnerUsername() == null || experiment.getOwnerUsername().trim().isEmpty()) {
            throw new ValidationException("ownerUsername не может быть пустым");
        }
    }
}

