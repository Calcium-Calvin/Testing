
package src.ui;

import src.db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class LoginFrame extends JFrame {

    // Same colors as ProductFrame
    private final Color HEADER_BG = new Color(13, 17, 26);          // header
    private final Color ACCENT = new Color(109, 74, 214);        // accent
    private final Color CARD = new Color(27, 33, 48);
    private final Color INPUT_BG = new Color(20, 25, 37);
    private final Color SELECTION = new Color(55, 48, 92);
    private final Color ACCENT_LIGHT = new Color(185, 165, 250);
    private final Color WHITE = Color.WHITE;                   // text on color
    private final Color MAIN_TEXT = new Color(230, 234, 242);  // main text
    private final Color GRAY_TEXT = new Color(150, 161, 182);  // secondary text
    private final Color BORDER = new Color(50, 60, 82);

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;

    public LoginFrame() {

        setTitle("E-Commerce System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        createGUI();

        // Size the window to fit its contents, then center it
        pack();
        setLocationRelativeTo(null);

        setVisible(true);
    }

    // =====================================================
    // CREATE GUI
    // =====================================================

    private void createGUI() {

        // =================================================
        // BRAND HEADER
        // =================================================

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(24, 40, 24, 40));

        JLabel lblLogo = new JLabel("SHOP");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 30));
        lblLogo.setForeground(WHITE);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle =
                new JLabel("E-Commerce System");

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        lblTitle.setForeground(ACCENT_LIGHT);

        lblTitle.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        header.add(lblLogo);
        header.add(Box.createVerticalStrut(4));
        header.add(lblTitle);

        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD);
        panel.setBorder(
                new EmptyBorder(24, 50, 28, 50)
        );

        // =================================================
        // SUBTITLE
        // =================================================

        JLabel lblSubtitle =
                new JLabel("Login to your account");

        lblSubtitle.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        lblSubtitle.setForeground(MAIN_TEXT);

        lblSubtitle.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // =================================================
        // USERNAME AND PASSWORD
        // =================================================

        txtUser = new JTextField();
        styleTextField(txtUser);

        txtPass = new JPasswordField();
        styleTextField(txtPass);

        // =================================================
        // SHOW PASSWORD
        // =================================================

        chkShowPassword =
                new JCheckBox("Show Password");

        chkShowPassword.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        chkShowPassword.setBackground(CARD);
        chkShowPassword.setForeground(MAIN_TEXT);
        chkShowPassword.setFocusPainted(false);

        chkShowPassword.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // =================================================
        // LOGIN BUTTON
        // =================================================

        btnLogin =
                new JButton("LOGIN");

        styleLoginButton(btnLogin);

        // =================================================
        // REGISTER TEXT
        // =================================================

        JLabel lblRegister =
                new JLabel("Don't have an account? Register here");

        lblRegister.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        lblRegister.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // =================================================
        // ADD COMPONENTS
        // =================================================

        panel.add(lblSubtitle);

        panel.add(
                Box.createVerticalStrut(20)
        );

        panel.add(createField("USERNAME", txtUser));

        panel.add(
                Box.createVerticalStrut(14)
        );

        panel.add(createField("PASSWORD", txtPass));

        panel.add(
                Box.createVerticalStrut(8)
        );

        panel.add(chkShowPassword);

        panel.add(
                Box.createVerticalStrut(16)
        );

        panel.add(btnLogin);

        panel.add(
                Box.createVerticalStrut(15)
        );

        panel.add(lblRegister);

        add(header, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        // =================================================
        // EVENTS
        // =================================================

        btnLogin.addActionListener(
                e -> login()
        );

        // Enter in the username field
        txtUser.addActionListener(
                e -> {

                    if (txtPass.getPassword().length == 0) {
                        txtPass.requestFocusInWindow();
                    } else {
                        login();
                    }
                }
        );

        txtPass.addActionListener(
                e -> login()
        );

        // The look and feel's own masking character
        char defaultEchoChar = txtPass.getEchoChar();

        chkShowPassword.addActionListener(
                e -> {

                    if (chkShowPassword.isSelected()) {

                        txtPass.setEchoChar((char) 0);

                    } else {

                        txtPass.setEchoChar(defaultEchoChar);
                    }
                }
        );
    }

    // =====================================================
    // STYLING HELPERS
    // =====================================================

    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setBackground(INPUT_BG);
        field.setForeground(MAIN_TEXT);
        field.setCaretColor(MAIN_TEXT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(MAIN_TEXT);
        field.setPreferredSize(new Dimension(300, 38));
        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(6, 10, 6, 10)
                )
        );
    }

    private JPanel createField(String title, JTextField field) {

        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(GRAY_TEXT);

        JPanel fieldPanel = new JPanel(new BorderLayout(0, 5));
        fieldPanel.setBackground(CARD);
        fieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);
        fieldPanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        fieldPanel.getPreferredSize().height
                )
        );

        return fieldPanel;
    }

    private void styleLoginButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(ACCENT);
        button.setForeground(WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 15, 12, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Stretch to the same width as the fields
        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        button.getPreferredSize().height
                )
        );

        button.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        button.setBackground(ACCENT.darker());
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        button.setBackground(ACCENT);
                    }
                }
        );
    }

    // =====================================================
    // LOGIN
    // =====================================================

    private void login() {

        String username =
                txtUser.getText().trim();

        String password =
                new String(
                        txtPass.getPassword()
                );

        // =================================================
        // VALIDATION
        // =================================================

        if (username.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password.",
                    "Login Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =================================================
        // DATABASE CONNECTION
        // =================================================

        try (
                Connection conn =
                        DatabaseConnection.getConnection()
        ) {

            if (conn == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to connect to the database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // =================================================
            // SQL QUERY
            // =================================================

            String sql =
                    "SELECT id, username "
                    + "FROM users "
                    + "WHERE username = ? "
                    + "AND password = ?";

            // =================================================
            // PREPARED STATEMENT
            // =================================================

            try (
                    PreparedStatement ps =
                            conn.prepareStatement(sql)
            ) {

                ps.setString(1, username);
                ps.setString(2, password);

                // =================================================
                // EXECUTE QUERY
                // =================================================

                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    if (rs.next()) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Welcome, " + username + "!",
                                "Login Successful",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        // Close login window
                        dispose();

                        // Open product management
                        new ProductFrame();

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Invalid username or password.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE
                        );

                        txtPass.setText("");
                        txtPass.requestFocus();
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "A database error occurred:\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        DarkTheme.apply();

        SwingUtilities.invokeLater(
                () -> new LoginFrame()
        );
    }
}

