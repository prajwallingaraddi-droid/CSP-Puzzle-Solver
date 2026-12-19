package csp;

import csp.puzzles.Cryptarithmetic;
import csp.puzzles.MapColoring;
import csp.puzzles.Sudoku;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Dependency-free test runner: {@code java -cp out csp.SolverTests}. */
public final class SolverTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        run("Australia can be coloured with 3 colours", SolverTests::australiaThreeColours);
        run("Australia colouring is valid under every technique combination", SolverTests::allConfigsOnMap);
        run("Triangle is not 2-colourable", SolverTests::triangleNotTwoColourable);
        run("Sudoku sample is solved and valid", SolverTests::sudokuSolved);
        run("Sudoku rejects malformed input", SolverTests::sudokuRejectsBadInput);
        run("SEND + MORE = MONEY has the known solution", SolverTests::sendMoreMoney);
        run("Cryptarithmetic rejects missing '='", SolverTests::cryptRejectsMissingEquals);

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + " -> " + t);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    // ---------------------------------------------------------------- tests

    private static void australiaThreeColours() {
        CSP<String> csp = MapColoring.buildCsp(
                MapColoring.parseAdjacency(MapColoring.AUSTRALIA), List.of("Red", "Green", "Blue"));
        Map<String, String> solution = new Solver(Solver.Config.everything()).solve(csp);
        check(solution != null, "expected a colouring");
        check(csp.isSolution(solution), "colouring violates a constraint");
    }

    private static void allConfigsOnMap() {
        CSP<String> csp = MapColoring.buildCsp(
                MapColoring.parseAdjacency(MapColoring.AUSTRALIA), List.of("Red", "Green", "Blue"));
        for (boolean fc : new boolean[]{true, false}) {
            for (boolean mrv : new boolean[]{true, false}) {
                for (boolean ac3 : new boolean[]{true, false}) {
                    Map<String, String> solution =
                            new Solver(new Solver.Config(fc, mrv, ac3)).solve(csp);
                    check(solution != null && csp.isSolution(solution),
                            "config fc=" + fc + " mrv=" + mrv + " ac3=" + ac3 + " failed");
                }
            }
        }
    }

    private static void triangleNotTwoColourable() {
        CSP<String> csp = MapColoring.buildCsp(
                MapColoring.parseAdjacency("A: B, C\nB: A, C\nC: A, B"), List.of("Red", "Green"));
        check(new Solver().solve(csp) == null, "a triangle cannot be 2-coloured");
    }

    private static void sudokuSolved() {
        int[][] grid = Sudoku.parse(Sudoku.SAMPLE);
        Map<String, Integer> solution = new Solver().solve(Sudoku.buildCsp(grid));
        check(solution != null, "sample Sudoku should be solvable");

        int[][] out = Sudoku.toGrid(solution);
        check(isValidSudoku(out), "solution breaks a row, column or box");
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] != 0) {
                    check(out[r][c] == grid[r][c], "given cell " + r + "," + c + " was changed");
                }
            }
        }
    }

    private static void sudokuRejectsBadInput() {
        boolean threw = false;
        try {
            Sudoku.parse("123");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        check(threw, "short input should be rejected");
    }

    private static void sendMoreMoney() {
        Cryptarithmetic.Puzzle puzzle = Cryptarithmetic.parse("SEND + MORE = MONEY");
        Map<String, Integer> solution = new Solver().solve(Cryptarithmetic.buildCsp(puzzle));
        check(solution != null, "SEND + MORE = MONEY is solvable");

        Map<String, Integer> expected = Map.of(
                "S", 9, "E", 5, "N", 6, "D", 7, "M", 1, "O", 0, "R", 8, "Y", 2);
        check(solution.equals(expected), "unexpected assignment: " + solution);
        check(Cryptarithmetic.decode(solution, puzzle).equals("9567 + 1085 = 10652"),
                "decoded equation is wrong");
    }

    private static void cryptRejectsMissingEquals() {
        boolean threw = false;
        try {
            Cryptarithmetic.parse("SEND + MORE");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        check(threw, "a puzzle without '=' should be rejected");
    }

    private static boolean isValidSudoku(int[][] g) {
        for (int i = 0; i < 9; i++) {
            Set<Integer> row = new HashSet<>();
            Set<Integer> col = new HashSet<>();
            Set<Integer> box = new HashSet<>();
            for (int j = 0; j < 9; j++) {
                row.add(g[i][j]);
                col.add(g[j][i]);
                box.add(g[(i / 3) * 3 + j / 3][(i % 3) * 3 + j % 3]);
            }
            if (!isFullDigitSet(row) || !isFullDigitSet(col) || !isFullDigitSet(box)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isFullDigitSet(Set<Integer> values) {
        return values.size() == 9 && !values.contains(0);
    }
}
