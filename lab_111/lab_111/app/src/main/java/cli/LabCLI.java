package cli;


import domain.MeasurementParam;
import service.*;
import util.CommandParser;
import validation.ValidationException;

import java.util.*;

public class LabCLI {
    private final ExperimentService experimentService;
    private final RunService runService;
    private final RunResultService runResultService;
    private final Scanner scanner;
    private boolean running = true;

    public LabCLI(ExperimentService experimentService, RunService runService, RunResultService runResultService) {
        this.experimentService = experimentService;
        this.runService = runService;
        this.runResultService = runResultService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("Laboratory Management CLI. Type 'help' for commands.");
        while (running) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            CommandParser.ParsedCommand parsed = CommandParser.parse(line);
            String command = parsed.getCommand();
            List<String> args = parsed.getArgs();
            try {
                executeCommand(command, args);
            } catch (ValidationException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Внутренняя ошибка: " + e.getMessage());
            }
        }
    }

    private void executeCommand(String command, List<String> args) throws ValidationException {
        switch (command) {
            case "help":
                printHelp();
                break;
            case "exit":
                running = false;
                break;
            case "exp_create":
                cmdExpCreate();
                break;
            case "exp_list":
                cmdExpList(args);
                break;
            case "exp_show":
                cmdExpShow(args);
                break;
            case "exp_update":
                cmdExpUpdate(args);
                break;
            case "run_add":
                cmdRunAdd(args);
                break;
            case "run_list":
                cmdRunList(args);
                break;
            case "run_show":
                cmdRunShow(args);
                break;
            case "res_add":
                cmdResAdd(args);
                break;
            case "res_list":
                cmdResList(args);
                break;
            case "exp_summary":
                cmdExpSummary(args);
                break;
            default:
                System.out.println("Неизвестная команда. Введите 'help' для списка команд.");
        }
    }

    private void printHelp() {
        System.out.println("Доступные команды:");
        System.out.println("  help                                   - показать эту справку");
        System.out.println("  exit                                   - выход");
        System.out.println("  exp_create                             - создать эксперимент (интерактивно)");
        System.out.println("  exp_list [--mine]                      - список экспериментов");
        System.out.println("  exp_show <id>                          - показать эксперимент");
        System.out.println("  exp_update <id> name=... description=... - обновить эксперимент");
        System.out.println("  run_add <experiment_id>                - добавить запуск (интерактивно)");
        System.out.println("  run_list <experiment_id> [--last N]    - список запусков");
        System.out.println("  run_show <run_id>                      - показать запуск");
        System.out.println("  res_add <run_id>                       - добавить результат (интерактивно)");
        System.out.println("  res_list <run_id> [--param PARAM]      - список результатов");
        System.out.println("  exp_summary <experiment_id>            - сводка по эксперименту");
    }

    private void cmdExpCreate() throws ValidationException {
        System.out.print("Название: ");
        String name = scanner.nextLine().trim();
        System.out.print("Описание (можно пусто): ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) description = null;
        experimentService.create(name, description, "SYSTEM");
        System.out.println("OK experiment created");
    }

    private void cmdExpList(List<String> args) {
        var experiments = experimentService.listAll();
        if (experiments.isEmpty()) {
            System.out.println("Нет экспериментов.");
            return;
        }
        System.out.printf("%-5s %-30s%n", "ID", "Name");
        for (var exp : experiments) {
            System.out.printf("%-5d %-30s%n", exp.getId(), exp.getName());
        }
    }

    private void cmdExpShow(List<String> args) {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите id эксперимента");
            return;
        }
        long id;
        try {
            id = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: id должно быть числом");
            return;
        }
        var exp = experimentService.get(id);
        if (exp == null) {
            System.out.println("Ошибка: эксперимент с id=" + id + " не найден");
            return;
        }
        var runs = runService.listByExperiment(id);
        System.out.printf("Experiment #%d%n", exp.getId());
        System.out.printf("name: %s%n", exp.getName());
        System.out.printf("description: %s%n", exp.getDescription() == null ? "" : exp.getDescription());
        System.out.printf("runs: %d%n", runs.size());
    }

    private void cmdExpUpdate(List<String> args) throws ValidationException {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите id эксперимента");
            return;
        }
        long id;
        try {
            id = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: id должно быть числом");
            return;
        }
        Map<String, String> fields = new HashMap<>();
        for (int i = 1; i < args.size(); i++) {
            String pair = args.get(i);
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                fields.put(kv[0], kv[1]);
            } else {
                System.out.println("Предупреждение: игнорирую аргумент " + pair);
            }
        }
        experimentService.update(id, fields);
        System.out.println("OK experiment updated");
    }

    private void cmdRunAdd(List<String> args) throws ValidationException {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите experiment_id");
            return;
        }
        long experimentId;
        try {
            experimentId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: experiment_id должно быть числом");
            return;
        }
        System.out.print("Run name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Operator: ");
        String operator = scanner.nextLine().trim();
        runService.create(experimentId, name, operator);
        System.out.println("OK run added");
    }

    private void cmdRunList(List<String> args) {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите experiment_id");
            return;
        }
        long experimentId;
        try {
            experimentId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: experiment_id должно быть числом");
            return;
        }
        int last = -1;
        for (int i = 1; i < args.size(); i++) {
            if (args.get(i).equals("--last") && i + 1 < args.size()) {
                try {
                    last = Integer.parseInt(args.get(i + 1));
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка: --last должно быть числом");
                    return;
                }
                i++;
            } else {
                System.out.println("Предупреждение: неизвестная опция " + args.get(i));
            }
        }
        var runs = runService.listByExperiment(experimentId);
        if (last > 0 && last < runs.size()) {
            runs = runs.subList(runs.size() - last, runs.size());
        }
        if (runs.isEmpty()) {
            System.out.println("Нет запусков.");
            return;
        }
        System.out.printf("%-5s %-20s %-10s %s%n", "ID", "Run name", "Operator", "Time");
        for (var run : runs) {
            System.out.printf("%-5d %-20s %-10s %s%n",
                    run.getId(),
                    run.getName(),
                    run.getOperatorName(),
                    run.getCreatedAt().toString().replace("T", " ").substring(0, 19));
        }
    }

    private void cmdRunShow(List<String> args) {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите run_id");
            return;
        }
        long runId;
        try {
            runId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: run_id должно быть числом");
            return;
        }
        var run = runService.get(runId);
        if (run == null) {
            System.out.println("Ошибка: запуск с id=" + runId + " не найден");
            return;
        }
        var results = runResultService.listByRun(runId);
        System.out.printf("Run #%d%n", run.getId());
        System.out.printf("experiment_id: %d%n", run.getExperimentId());
        System.out.printf("name: %s%n", run.getName());
        System.out.printf("results: %d%n", results.size());
    }

    private void cmdResAdd(List<String> args) throws ValidationException {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите run_id");
            return;
        }
        long runId;
        try {
            runId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: run_id должно быть числом");
            return;
        }
        System.out.print("Параметр (PH/CONDUCTIVITY/TURBIDITY/NITRATE): ");
        String paramStr = scanner.nextLine().trim().toUpperCase();
        MeasurementParam param;
        try {
            param = MeasurementParam.valueOf(paramStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: неизвестный параметр");
            return;
        }
        System.out.print("Значение: ");
        double value;
        try {
            value = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: значение должно быть числом");
            return;
        }
        System.out.print("Единицы: ");
        String unit = scanner.nextLine().trim();
        if (unit.isEmpty()) {
            System.out.println("Ошибка: единицы не могут быть пустыми");
            return;
        }
        System.out.print("Комментарий (можно пусто): ");
        String comment = scanner.nextLine().trim();
        if (comment.isEmpty()) comment = null;
        runResultService.create(runId, param, value, unit, comment);
        System.out.println("OK result added");
    }

    private void cmdResList(List<String> args) {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите run_id");
            return;
        }
        long runId;
        try {
            runId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: run_id должно быть числом");
            return;
        }
        MeasurementParam filterParam = null;
        for (int i = 1; i < args.size(); i++) {
            if (args.get(i).equals("--param") && i + 1 < args.size()) {
                try {
                    filterParam = MeasurementParam.valueOf(args.get(i + 1).toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: неизвестный параметр");
                    return;
                }
                i++;
            } else {
                System.out.println("Предупреждение: неизвестная опция " + args.get(i));
            }
        }
        var results = runResultService.listByRun(runId);
        if (filterParam != null) {
            MeasurementParam finalFilterParam = filterParam; // effectively final
            results = results.stream().filter(r -> r.getParam() == finalFilterParam).toList();
        }
        if (results.isEmpty()) {
            System.out.println("Нет результатов.");
            return;
        }
        System.out.printf("%-5s %-12s %-8s %-6s %s%n", "ID", "Param", "Value", "Unit", "Comment");
        for (var res : results) {
            System.out.printf("%-5d %-12s %-8.2f %-6s %s%n",
                    res.getId(),
                    res.getParam(),
                    res.getValue(),
                    res.getUnit(),
                    res.getComment() == null ? "" : res.getComment());
        }
    }

    private void cmdExpSummary(List<String> args) {
        if (args.isEmpty()) {
            System.out.println("Ошибка: укажите experiment_id");
            return;
        }
        long experimentId;
        try {
            experimentId = Long.parseLong(args.get(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: experiment_id должно быть числом");
            return;
        }
        var statsMap = runResultService.getStatsForExperiment(experimentId);
        if (statsMap.isEmpty()) {
            System.out.println("Нет данных для эксперимента.");
            return;
        }
        for (var entry : statsMap.entrySet()) {
            var stats = entry.getValue();
            System.out.printf("%s: count=%d min=%.2f max=%.2f avg=%.2f%n",
                    entry.getKey(), stats.getCount(), stats.getMin(), stats.getMax(), stats.getAvg());
        }
    }
}
