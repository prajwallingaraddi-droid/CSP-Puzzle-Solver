package csp.puzzles;

import csp.CSP;
import csp.Constraint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Cryptarithmetic (e.g. SEND + MORE = MONEY) as a constraint-satisfaction problem.
 *
 * <p>Variables: each distinct letter. Domains: digits 0-9.
 * Constraints: all letters differ; leading letters are non-zero;
 * the sum of the addends equals the result.
 */
public final class Cryptarithmetic {

    private static final List<Integer> DIGITS = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

    /** A parsed puzzle such as {@code SEND + MORE = MONEY}. */
    public record Puzzle(List<String> addends, String result) {
        public List<String> words() {
            List<String> all = new ArrayList<>(addends);
            all.add(result);
            return all;
        }
    }

    private Cryptarithmetic() {
    }

    /** @throws IllegalArgumentException if the text is not of the form {@code A + B = C}. */
    public static Puzzle parse(String text) {
        String upper = text.trim().toUpperCase(Locale.ROOT);
        int eq = upper.indexOf('=');
        if (eq < 0) {
            throw new IllegalArgumentException("The puzzle must contain '=' (e.g. SEND + MORE = MONEY).");
        }
        String left = upper.substring(0, eq);
        String result = upper.substring(eq + 1).replace("=", "").trim();

        List<String> addends = new ArrayList<>();
        for (String part : left.split("\\+")) {
            addends.add(part.trim());
        }
        if (addends.size() < 2) {
            throw new IllegalArgumentException("Join at least two addends with '+'.");
        }

        Puzzle puzzle = new Puzzle(addends, result);
        for (String word : puzzle.words()) {
            if (!word.matches("[A-Z]+")) {
                throw new IllegalArgumentException("'" + word + "' must contain only letters A-Z.");
            }
        }
        return puzzle;
    }

    public static CSP<Integer> buildCsp(Puzzle puzzle) {
        TreeSet<String> letters = new TreeSet<>();
        for (String word : puzzle.words()) {
            for (char ch : word.toCharArray()) {
                letters.add(String.valueOf(ch));
            }
        }
        if (letters.size() > 10) {
            throw new IllegalArgumentException("At most 10 distinct letters are allowed.");
        }

        List<String> variables = new ArrayList<>(letters);
        Map<String, List<Integer>> domains = new HashMap<>();
        for (String letter : variables) {
            domains.put(letter, DIGITS);
        }

        List<Constraint<Integer>> constraints = new ArrayList<>();

        // Leading letters of multi-letter words cannot be zero.
        for (String word : puzzle.words()) {
            if (word.length() > 1) {
                String lead = word.substring(0, 1);
                constraints.add(Constraint.<Integer>of(List.of(lead), a -> a.get(lead) != 0, lead + " != 0"));
            }
        }

        // All letters must map to different digits.
        for (int i = 0; i < variables.size(); i++) {
            for (int j = i + 1; j < variables.size(); j++) {
                constraints.add(Constraint.notEqual(variables.get(i), variables.get(j)));
            }
        }

        // The arithmetic itself: sum of addends == result.
        constraints.add(Constraint.<Integer>of(variables, a -> {
            long lhs = 0;
            for (String addend : puzzle.addends()) {
                lhs += value(addend, a);
            }
            return lhs == value(puzzle.result(), a);
        }, "sum"));

        return new CSP<>(variables, domains, constraints);
    }

    /** Renders a solved puzzle, e.g. {@code 9567 + 1085 = 10652}. */
    public static String decode(Map<String, Integer> solution, Puzzle puzzle) {
        List<String> parts = new ArrayList<>();
        for (String addend : puzzle.addends()) {
            parts.add(digits(addend, solution));
        }
        return String.join(" + ", parts) + " = " + digits(puzzle.result(), solution);
    }

    private static long value(String word, Map<String, Integer> assignment) {
        long v = 0;
        for (char ch : word.toCharArray()) {
            v = v * 10 + assignment.get(String.valueOf(ch));
        }
        return v;
    }

    private static String digits(String word, Map<String, Integer> solution) {
        StringBuilder sb = new StringBuilder();
        for (char ch : word.toCharArray()) {
            sb.append(solution.get(String.valueOf(ch)));
        }
        return sb.toString();
    }
}
