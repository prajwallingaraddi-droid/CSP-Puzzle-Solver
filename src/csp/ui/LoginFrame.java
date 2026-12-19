package csp.ui;

import csp.auth.AuthService;
import csp.auth.Database;
import csp.auth.JdbcUserDao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Entry window: Login and Sign-up tabs. Opens {@link SolverApp} after a successful login. */
public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color ERROR = new Color(0xC92A2A);
    private static final Color SUCCESS = new Color(0x2B8A3E);

    private final AuthService auth;

    private final JTextField loginUser = new JTextField(18);
    private final JPasswordField loginPass = new JPasswordField(18);
    private final JLabel loginMsg = message();

    private final JTextField signUser = new JTextField(18);
    private final JTextField signEmail = new JTextField(18);
    private final JPasswordField signPass = new JPasswordField(18);
    private final JPasswordField signConfirm = new JPasswordField(18);
    private final JLabel signMsg = message();

    public LoginFrame(AuthService auth) {
        super("CSP Puzzle Solver - Sign in");
        this.auth = auth;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", loginPanel());
        tabs.addTab("Sign up", signupPanel());
        add(tabs);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel loginPanel() {
        JPanel p = form();
        JButton go = new JButton("Login");
        int r = 0;
        title(p, "Welcome back", r++);
        row(p, "Username", loginUser, r++);
        row(p, "Password", loginPass, r++);
        button(p, go, r++);
        full(p, loginMsg, r);
        go.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(go);
        return p;
    }

    private JPanel signupPanel() {
        JPanel p = form();
        JButton go = new JButton("Create account");
        int r = 0;
        title(p, "Create an account", r++);
        row(p, "Username", signUser, r++);
        row(p, "Email", signEmail, r++);
        row(p, "Password", signPass, r++);
        row(p, "Confirm password", signConfirm, r++);
        button(p, go, r++);
        full(p, signMsg, r);
        go.addActionListener(e -> doSignup());
        return p;
    }

    private void doLogin() {
        AuthService.Result res = auth.login(loginUser.getText(), new String(loginPass.getPassword()));
        if (res.ok()) {
            dispose();
            new SolverApp(res.message()).setVisible(true);
        } else {
            show(loginMsg, res.message(), false);
        }
    }

    private void doSignup() {
        AuthService.Result res = auth.signup(signUser.getText(), signEmail.getText(),
                new String(signPass.getPassword()), new String(signConfirm.getPassword()));
        show(signMsg, res.message(), res.ok());
        if (res.ok()) {
            loginUser.setText(signUser.getText().trim());
            signPass.setText("");
            signConfirm.setText("");
        }
    }

    // ---- small layout helpers
    private static JPanel form() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        return p;
    }

    private static JLabel message() {
        JLabel l = new JLabel(" ", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.PLAIN, 12f));
        return l;
    }

    private static void show(JLabel label, String text, boolean ok) {
        label.setForeground(ok ? SUCCESS : ERROR);
        label.setText("<html><div style='text-align:center;width:240px'>" + text + "</div></html>");
    }

    private static void title(JPanel p, String text, int row) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 16f));
        full(p, l, row);
    }

    private static void row(JPanel p, String label, java.awt.Component field, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.EAST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        p.add(field, c);
    }

    private static void button(JPanel p, JButton b, int row) {
        full(p, b, row);
    }

    private static void full(JPanel p, java.awt.Component comp, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.gridwidth = 2;
        c.insets = new Insets(8, 4, 4, 4);
        p.add(comp, c);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() ->
                new LoginFrame(new AuthService(new JdbcUserDao(new Database()))).setVisible(true));
    }
}
