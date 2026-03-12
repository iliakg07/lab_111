package validation;

import domain.RunResult;
import service.RunService;

public class RunResultValidator {
    public static void validate(RunResult result, RunService runService) throws ValidationException {
        if (!runService.exists(result.getRunId())) {
            throw new ValidationException("run с id=" + result.getRunId() + " не найден");
        }
        if (result.getParam() == null) {
            throw new ValidationException("param не может быть пустым");
        }
        if (!Double.isFinite(result.getValue())) {
            throw new ValidationException("value должно быть конечным числом");
        }
        if (result.getUnit() == null || result.getUnit().trim().isEmpty()) {
            throw new ValidationException("unit не может быть пустым");
        }
        if (result.getUnit().length() > 16) {
            throw new ValidationException("unit слишком длинное (макс. 16)");
        }
        if (result.getComment() != null && result.getComment().length() > 128) {
            throw new ValidationException("comment слишком длинное (макс. 128)");
        }
    }
}
