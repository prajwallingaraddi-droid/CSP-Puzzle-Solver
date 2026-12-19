
package csp.ui;
import javax.swing.table.JTableHeader;

import csp.CSP;
import csp.Solver;
import csp.puzzles.Cryptarithmetic;
import csp.puzzles.MapColoring;
import csp.puzzles.Sudoku;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JScrollBar;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Desktop front end for the CSP solver. Run with {@code main}. */
public final class SolverApp extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Map<String, Color> COLOURS = new LinkedHashMap<>();

    static {
        COLOURS.put("Red", new Color(0xFF6B6B));
        COLOURS.put("Green", new Color(0x51CF66));
        COLOURS.put("Blue", new Color(0x74C0FC));
        COLOURS.put("Yellow", new Color(0xFFD43B));
        COLOURS.put("Purple", new Color(0xB197FC));
        COLOURS.put("Orange", new Color(0xFFA94D));
    }

    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private final JCheckBox acBox = new JCheckBox("AC-3 propagation", true);
    private final JCheckBox fcBox = new JCheckBox("Forward checking", true);
    private final JCheckBox mrvBox = new JCheckBox("MRV ordering", true);
    private final JLabel statsLabel = new JLabel("Ready.");

    private final JTextArea sudokuInput = new JTextArea(Sudoku.SAMPLE, 9, 12);
    private final JLabel[][] boardCells = new JLabel[9][9];

    private final JTextArea mapInput = new JTextArea(MapColoring.AUSTRALIA, 8, 24);
    private final JTextField coloursField = new JTextField("Red, Green, Blue", 20);
    private final JPanel mapResult = new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final JTextField cryptInput = new JTextField("SEND + MORE = MONEY", 24);
    private final JLabel cryptEquation = new JLabel(" ");
    private final DefaultTableModel cryptModel =
            new DefaultTableModel(new Object[]{"Letter", "Digit"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public SolverApp() {
        this("guest");
    }

    public SolverApp(String username) {
        super("CSP Studio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1180, 790);
        getContentPane().setBackground(new Color(0x0B1220));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(0x0B1220));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x111827));
        header.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 3));
        brand.setOpaque(false);
        JLabel title = new JLabel("CSP STUDIO");
        title.setForeground(new Color(0xF1F5F9));
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel subtitle = new JLabel("CONSTRAINT SATISFACTION PUZZLE WORKSPACE");
        subtitle.setForeground(new Color(0x94A3B8));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        brand.add(title);
        brand.add(subtitle);

        JLabel user = new JLabel("Signed in as  " + username);
        user.setForeground(new Color(0xCBD5E1));
        user.setFont(new Font("SansSerif", Font.PLAIN, 13));
        header.add(brand, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 8));
        settings.setBackground(new Color(0x1E293B));
        settings.setBorder(new EmptyBorder(8, 18, 8, 18));
        styleCheckBox(acBox);
        styleCheckBox(fcBox);
        styleCheckBox(mrvBox);
        settings.add(sectionLabel("SOLVER TECHNIQUES"));
        settings.add(acBox);
        settings.add(fcBox);
        settings.add(mrvBox);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.setBackground(new Color(0x111827));
        tabs.setForeground(new Color(0xE2E8F0));
        tabs.addTab("  Sudoku  ", sudokuPanel());
        tabs.addTab("  Map Coloring  ", mapPanel());
        tabs.addTab("  Cryptarithmetic  ", cryptPanel());

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(new Color(0x0B1220));
        center.setBorder(new EmptyBorder(20, 22, 14, 22));
        center.add(settings, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);

        statsLabel.setOpaque(true);
        statsLabel.setBackground(new Color(0x111827));
        statsLabel.setForeground(new Color(0x93C5FD));
        statsLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statsLabel.setBorder(new EmptyBorder(13, 22, 13, 22));

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(statsLabel, BorderLayout.SOUTH);
        setContentPane(root);
        setLocationRelativeTo(null);
    }

    private static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(0x94A3B8));
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        return label;
    }

    private static void styleCheckBox(JCheckBox box) {
        box.setOpaque(false);
        box.setForeground(new Color(0xCBD5E1));
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setFocusPainted(false);
    }

    private static void styleButton(JButton button) {
        button.setBackground(new Color(0x2563EB));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void styleTextArea(JTextArea area) {
        area.setBackground(new Color(0x0F172A));
        area.setForeground(new Color(0xE2E8F0));
        area.setCaretColor(Color.WHITE);
        area.setFont(MONO);
        area.setBorder(new EmptyBorder(12, 12, 12, 12));
    }

    private static void styleTextField(JTextField field) {
        field.setBackground(new Color(0x0F172A));
        field.setForeground(new Color(0xE2E8F0));
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x334155)),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private static JPanel darkCard(String titleText) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(new Color(0x1E293B));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x334155)),
                new EmptyBorder(16, 16, 16, 16)));
        JLabel heading = new JLabel(titleText);
        heading.setForeground(new Color(0xF1F5F9));
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    // ----------------------------------------------------------------- Sudoku

    private JPanel sudokuPanel() {
        sudokuInput.setRows(9);
        sudokuInput.setColumns(14);
        styleTextArea(sudokuInput);

        JPanel board = new JPanel(new GridLayout(9, 9, 1, 1));
        board.setBackground(new Color(0x64748B));
        board.setBorder(new EmptyBorder(2, 2, 2, 2));
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground((r / 3 + c / 3) % 2 == 0
                        ? new Color(0x172338) : new Color(0x1E2D43));
                cell.setForeground(new Color(0xE2E8F0));
                cell.setFont(new Font("SansSerif", Font.BOLD, 19));
                cell.setPreferredSize(new Dimension(48, 48));
                cell.setBorder(BorderFactory.createMatteBorder(
                        r % 3 == 0 ? 2 : 1, c % 3 == 0 ? 2 : 1,
                        r == 8 ? 2 : 1, c == 8 ? 2 : 1,
                        new Color(0x475569)));
                boardCells[r][c] = cell;
                board.add(cell);
            }
        }

        JButton solve = new JButton("Solve Sudoku");
        styleButton(solve);
        solve.addActionListener(e -> solveSudoku());

        JPanel inputCard = darkCard("PUZZLE INPUT");
        JLabel hint = new JLabel("Enter 9 rows. Use 0 or . for empty cells.");
        hint.setForeground(new Color(0x94A3B8));
        inputCard.add(hint, BorderLayout.CENTER);
        JPanel inputBody = new JPanel(new BorderLayout(0, 12));
        inputBody.setBackground(new Color(0x1E293B));
        inputBody.add(new JScrollPane(sudokuInput), BorderLayout.CENTER);
        inputBody.add(solve, BorderLayout.SOUTH);
        inputCard.add(inputBody, BorderLayout.SOUTH);
        inputCard.setPreferredSize(new Dimension(310, 470));

        JPanel boardCard = darkCard("SOLUTION PREVIEW");
        JPanel boardWrap = new JPanel(new GridBagLayout());
        boardWrap.setBackground(new Color(0x1E293B));
        boardWrap.add(board);
        boardCard.add(boardWrap, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(18, 18));
        panel.setBackground(new Color(0x0B1220));
        panel.setBorder(new EmptyBorder(18, 4, 8, 4));
        panel.add(inputCard, BorderLayout.WEST);
        panel.add(boardCard, BorderLayout.CENTER);
        return panel;
    }

    private void solveSudoku() {
        try {
            int[][] grid = Sudoku.parse(sudokuInput.getText());
            Solver solver = newSolver();
            Map<String, Integer> solution = solver.solve(Sudoku.buildCsp(grid));
            showStats(solver);
            if (solution == null) {
                renderBoard(grid, null);
                JOptionPane.showMessageDialog(this, "This puzzle has no solution.",
                        "No solution", JOptionPane.WARNING_MESSAGE);
            } else {
                renderBoard(grid, Sudoku.toGrid(solution));
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /** Shows givens in black and solver-filled values in blue. */
    private void renderBoard(int[][] givens, int[][] values) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int shown = values == null ? givens[r][c] : values[r][c];
                JLabel cell = boardCells[r][c];
                cell.setText(shown == 0 ? "" : String.valueOf(shown));
                cell.setForeground(givens[r][c] != 0
                        ? new Color(0xF8FAFC) : new Color(0x60A5FA));
            }
        }
    }

    // ------------------------------------------------------------ Map colouring

    private JPanel mapPanel() {
        styleTextArea(mapInput);
        styleTextField(coloursField);

        JButton solve = new JButton("Generate colouring");
        styleButton(solve);
        solve.addActionListener(e -> solveMap());

        JPanel form = darkCard("REGION ADJACENCY");
        JLabel hint = new JLabel("Format: Region: Neighbour, Neighbour, ...");
        hint.setForeground(new Color(0x94A3B8));
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(new Color(0x1E293B));
        body.add(hint, BorderLayout.NORTH);
        body.add(new JScrollPane(mapInput), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setBackground(new Color(0x1E293B));
        JLabel colourLabel = new JLabel("Available colours");
        colourLabel.setForeground(new Color(0xCBD5E1));
        bottom.add(colourLabel);
        bottom.add(coloursField);
        bottom.add(solve);
        body.add(bottom, BorderLayout.SOUTH);
        form.add(body, BorderLayout.CENTER);

        mapResult.setBackground(new Color(0x1E293B));
        mapResult.setBorder(new EmptyBorder(10, 4, 4, 4));
        JPanel resultCard = darkCard("COLOUR ASSIGNMENTS");
        JScrollPane resultScroll = new JScrollPane(mapResult);
        resultScroll.setBorder(BorderFactory.createEmptyBorder());
        resultScroll.getViewport().setBackground(new Color(0x1E293B));
        resultCard.add(resultScroll, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(new Color(0x0B1220));
        panel.setBorder(new EmptyBorder(18, 4, 8, 4));
        panel.add(form, BorderLayout.CENTER);
        panel.add(resultCard, BorderLayout.SOUTH);
        resultCard.setPreferredSize(new Dimension(500, 150));
        return panel;
    }

    private void solveMap() {
        try {
            Map<String, List<String>> adjacency = MapColoring.parseAdjacency(mapInput.getText());
            List<String> colours = Arrays.stream(coloursField.getText().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            CSP<String> csp = MapColoring.buildCsp(adjacency, colours);

            Solver solver = newSolver();
            Map<String, String> solution = solver.solve(csp);
            showStats(solver);

            mapResult.removeAll();
            if (solution == null) {
                mapResult.add(new JLabel("No valid colouring exists with these colours."));
            } else {
                for (String region : new TreeSet<>(solution.keySet())) {
                    String colour = solution.get(region);
                    JLabel chip = new JLabel(region + ": " + colour);
                    chip.setOpaque(true);
                    chip.setBackground(COLOURS.getOrDefault(colour, new Color(0x64748B)));
                    chip.setForeground(new Color(0x0F172A));
                    chip.setFont(new Font("SansSerif", Font.BOLD, 13));
                    chip.setBorder(new EmptyBorder(4, 8, 4, 8));
                    mapResult.add(chip);
                }
            }
            mapResult.revalidate();
            mapResult.repaint();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // ----------------------------------------------------------- Cryptarithmetic

    private JPanel cryptPanel() {
        styleTextField(cryptInput);

        JButton solve = new JButton("Solve equation");
        styleButton(solve);
        solve.addActionListener(e -> solveCrypt());

        JPanel form = darkCard("CRYPTARITHMETIC PUZZLE");
        JPanel entry = new JPanel(new BorderLayout(10, 0));
        entry.setBackground(new Color(0x1E293B));
        JLabel prompt = new JLabel("Equation");
        prompt.setForeground(new Color(0xCBD5E1));
        entry.add(prompt, BorderLayout.WEST);
        entry.add(cryptInput, BorderLayout.CENTER);
        entry.add(solve, BorderLayout.EAST);
        form.add(entry, BorderLayout.CENTER);

        cryptEquation.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        cryptEquation.setForeground(new Color(0x60A5FA));
        cryptEquation.setBorder(new EmptyBorder(12, 4, 12, 4));

        JTable table = new JTable(cryptModel);
        table.setBackground(new Color(0x172338));
        table.setForeground(new Color(0xE2E8F0));
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(32);
        table.setGridColor(new Color(0x334155));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(0x1D4ED8));
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(new Color(0x0F172A));
        tableHeader.setForeground(new Color(0x93C5FD));
        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel result = darkCard("SOLUTION");
        JPanel resultBody = new JPanel(new BorderLayout(0, 12));
        resultBody.setBackground(new Color(0x1E293B));
        resultBody.add(cryptEquation, BorderLayout.NORTH);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(new Color(0x172338));
        resultBody.add(tableScroll, BorderLayout.CENTER);
        result.add(resultBody, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(new Color(0x0B1220));
        panel.setBorder(new EmptyBorder(18, 4, 8, 4));
        panel.add(form, BorderLayout.NORTH);
        panel.add(result, BorderLayout.CENTER);
        return panel;
    }

    private void solveCrypt() {
        try {
            Cryptarithmetic.Puzzle puzzle = Cryptarithmetic.parse(cryptInput.getText());
            Solver solver = newSolver();
            Map<String, Integer> solution = solver.solve(Cryptarithmetic.buildCsp(puzzle));
            showStats(solver);

            cryptModel.setRowCount(0);
            if (solution == null) {
                cryptEquation.setText("No digit assignment satisfies this puzzle.");
                return;
            }
            cryptEquation.setText(Cryptarithmetic.decode(solution, puzzle));
            for (String letter : new TreeSet<>(solution.keySet())) {
                cryptModel.addRow(new Object[]{letter, solution.get(letter)});
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ helpers

    private Solver newSolver() {
        return new Solver(new Solver.Config(fcBox.isSelected(), mrvBox.isSelected(), acBox.isSelected()));
    }

    private void showStats(Solver solver) {
        Solver.Stats s = solver.stats();
        statsLabel.setText(String.format(
                "Nodes: %,d    Backtracks: %,d    Values pruned: %,d    Time: %.1f ms",
                s.nodes, s.backtracks, s.valuesPruned, s.elapsedMillis()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // Start from the login screen. Use csp.ui.LoginFrame as the main class.
        LoginFrame.main(args);
    }
}
