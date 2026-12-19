package csp.puzzles;

import csp.CSP;
import csp.Constraint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Sudoku as a constraint-satisfaction problem.
 *
 * <p>Variables: the 81 cells, named "row,col" (0-based).
 * Domains: {1..9} for blanks, a single value for givens.
 * Constraints: all cells in each row, column and 3x3 box are different.
 */
public final class Sudoku {

    public static final String SAMPLE = """
            530070000
            600195000
            098000060
            800060003
            400803001
            700020006
            060000280
            000419005
            000080079
            """;

    private static final List<Integer> ALL_DIGITS = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);

    private Sudoku() {
    }

    public static String cell(int row, int col) {
        return row + "," + col;
    }

    /**
     * Parses 81 cell characters. Whitespace is ignored; '0' or '.' marks a blank.
     *
     * @throws IllegalArgumentException if the input is the wrong size or contains invalid characters
     */
    public static int[][] parse(String text) {
        StringBuilder digits = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (!Character.isWhitespace(ch)) {
                digits.append(ch);
            }
        }
        if (digits.length() != 81) {
            throw new IllegalArgumentException("A Sudoku needs 81 cells; found " + digits.length() + ".");
        }

        int[][] grid = new int[9][9];
        for (int i = 0; i < 81; i++) {
            char ch = digits.charAt(i);
            int value;
            if (ch == '.' || ch == '0') {
                value = 0;
            } else if (ch >= '1' && ch <= '9') {
                value = ch - '0';
            } else {
                throw new IllegalArgumentException(
                        "Invalid character '" + ch + "'; use digits 1-9 or '.' for blanks.");
            }
            grid[i / 9][i % 9] = value;
        }
        return grid;
    }

    public static CSP<Integer> buildCsp(int[][] grid) {
        List<String> variables = new ArrayList<>();
        Map<String, List<Integer>> domains = new HashMap<>();

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String name = cell(r, c);
                variables.add(name);
                int given = grid[r][c];
                domains.put(name, given != 0 ? List.of(given) : ALL_DIGITS);
            }
        }

        // Each pair of cells that share a row, column or box needs a "different" constraint.
        // A pair can share more than one group, so de-duplicate.
        List<Constraint<Integer>> constraints = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (List<String> group : groups()) {
            for (int i = 0; i < group.size(); i++) {
                for (int j = i + 1; j < group.size(); j++) {
                    String a = group.get(i);
                    String b = group.get(j);
                    String key = a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
                    if (seen.add(key)) {
                        constraints.add(Constraint.notEqual(a, b));
                    }
                }
            }
        }

        return new CSP<>(variables, domains, constraints);
    }

    /** Converts a solver assignment back into a 9x9 grid. */
    public static int[][] toGrid(Map<String, Integer> assignment) {
        int[][] grid = new int[9][9];
        for (Map.Entry<String, Integer> e : assignment.entrySet()) {
            String[] parts = e.getKey().split(",");
            grid[Integer.parseInt(parts[0])][Integer.parseInt(parts[1])] = e.getValue();
        }
        return grid;
    }

    private static List<List<String>> groups() {
        List<List<String>> groups = new ArrayList<>();
        for (int r = 0; r < 9; r++) {          // rows
            List<String> g = new ArrayList<>();
            for (int c = 0; c < 9; c++) {
                g.add(cell(r, c));
            }
            groups.add(g);
        }
        for (int c = 0; c < 9; c++) {          // columns
            List<String> g = new ArrayList<>();
            for (int r = 0; r < 9; r++) {
                g.add(cell(r, c));
            }
            groups.add(g);
        }
        for (int br = 0; br < 3; br++) {       // boxes
            for (int bc = 0; bc < 3; bc++) {
                List<String> g = new ArrayList<>();
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        g.add(cell(br * 3 + r, bc * 3 + c));
                    }
                }
                groups.add(g);
            }
        }
        return groups;
    }
}
