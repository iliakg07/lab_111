package util;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {
    public static ParsedCommand parse(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (char c : input.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ' ' && !inQuotes) {
                if (sb.length() > 0) {
                    tokens.add(sb.toString());
                    sb.setLength(0);
                }
            } else {
                sb.append(c);
            }
        }
        if (sb.length() > 0) {
            tokens.add(sb.toString());
        }
        if (tokens.isEmpty()) {
            return new ParsedCommand("", new ArrayList<>());
        }
        String command = tokens.get(0);
        List<String> args = tokens.subList(1, tokens.size());
        return new ParsedCommand(command, args);
    }

    public static class ParsedCommand {
        private final String command;
        private final List<String> args;

        public ParsedCommand(String command, List<String> args) {
            this.command = command;
            this.args = args;
        }

        public String getCommand() { return command; }
        public List<String> getArgs() { return args; }
    }
}
