package io.github.testdesign.decision;

import io.github.testdesign.internal.TypeConverter;
import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parses decision-table rows and expands {@code *} wildcards.
 */
public final class DecisionTableParser {

    private DecisionTableParser() {
    }

    /**
     * One expanded decision-table case.
     *
     * @param conditions boolean conditions in declaration order
     * @param result     raw result token after {@code ->}
     */
    public record DecisionCase(boolean[] conditions, String result) {
    }

    public static List<DecisionCase> parse(String[] rows) {
        if (rows == null || rows.length == 0) {
            throw new ParameterResolutionException("@DecisionTableSource requires at least one row");
        }
        List<DecisionCase> cases = new ArrayList<>();
        Integer expectedConditions = null;
        for (String row : rows) {
            ParsedRow parsed = parseRow(row);
            if (expectedConditions == null) {
                expectedConditions = parsed.tokens.size();
            } else if (expectedConditions != parsed.tokens.size()) {
                throw new ParameterResolutionException(
                        "Decision table rows must declare the same number of conditions: " + row);
            }
            expand(parsed.tokens, 0, new boolean[parsed.tokens.size()], parsed.result, cases);
        }
        return List.copyOf(cases);
    }

    private static void expand(
            List<String> tokens,
            int index,
            boolean[] current,
            String result,
            List<DecisionCase> cases
    ) {
        if (index == tokens.size()) {
            cases.add(new DecisionCase(current.clone(), result));
            return;
        }
        String token = tokens.get(index);
        if ("*".equals(token)) {
            current[index] = true;
            expand(tokens, index + 1, current, result, cases);
            current[index] = false;
            expand(tokens, index + 1, current, result, cases);
            return;
        }
        current[index] = TypeConverter.parseBoolean(token);
        expand(tokens, index + 1, current, result, cases);
    }

    private static ParsedRow parseRow(String row) {
        if (row == null || row.isBlank()) {
            throw new ParameterResolutionException("Decision table row must not be blank");
        }
        int arrow = row.indexOf("->");
        if (arrow < 0) {
            throw new ParameterResolutionException(
                    "Decision table row must contain '->': " + row);
        }
        String left = row.substring(0, arrow).trim();
        String result = row.substring(arrow + 2).trim();
        if (left.isEmpty() || result.isEmpty()) {
            throw new ParameterResolutionException("Decision table row is incomplete: " + row);
        }
        String[] rawTokens = left.split(",");
        List<String> tokens = new ArrayList<>(rawTokens.length);
        for (String rawToken : rawTokens) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                throw new ParameterResolutionException("Decision table row contains an empty condition: " + row);
            }
            if (!"*".equals(token)) {
                String normalized = token.toLowerCase(Locale.ROOT);
                if (!"true".equals(normalized) && !"false".equals(normalized)) {
                    throw new ParameterResolutionException(
                            "Decision table condition must be true, false, or *: " + token);
                }
            }
            tokens.add(token);
        }
        return new ParsedRow(tokens, result);
    }

    private record ParsedRow(List<String> tokens, String result) {
    }
}
