package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public Login() {

        setTitle("Admin Login");
        setSize(600, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        initUI();
        setVisible(true);
    }

    private void initUI() {

        // ===== Background gradient =====
        JPanel background = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(33, 47, 61),
                        0, getHeight(), new Color(44, 62, 80));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        // ===== Floating card =====
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(50, 50, 40, 50));
        card.setPreferredSize(new Dimension(420, 400));

        card.setOpaque(true);
        card.setBorder(new CompoundBorder(
                new EmptyBorder(15, 15, 15, 15),
                new LineBorder(new Color(200, 200, 200), 1, true)
        ));

        background.add(card);

        // ===== Title =====
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(33, 47, 61));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your admin account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(40));

        // ===== Email Field =====
        emailField = createModernField();
        card.add(createFieldGroup("Email", emailField));
        card.add(Box.createVerticalStrut(25));

        // ===== Password Field =====
        passwordField = new JPasswordField();
        styleField(passwordField);
        card.add(createFieldGroup("Password", passwordField));
        card.add(Box.createVerticalStrut(40));

        // ===== Login Button =====
        JButton loginButton = new JButton("SIGN IN");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(250, 50));
        loginButton.setBackground(new Color(52, 152, 219));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(new EmptyBorder(12, 20, 12, 20));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(52, 152, 219));
            }
        });

        loginButton.addActionListener(e -> login());
        card.add(loginButton);

        getRootPane().setDefaultButton(loginButton);
    }

    private JTextField createModernField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(300, 40));
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(new Color(245, 245, 245));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {

        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(Color.WHITE);
        group.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(70, 70, 70));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        field.setAlignmentX(Component.CENTER_ALIGNMENT);

        group.add(label);
        group.add(Box.createVerticalStrut(8));
        group.add(field);

        return group;
    }

    private void login() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter email and password");
            return;
        }

        try {
            // WAMP MySQL connection
            String url = "jdbc:mysql://localhost:3306/elearning_db";
            String user = "root";
            String pass = ""; // default WAMP password is empty

            Connection con = DriverManager.getConnection(url, user, pass);

            String sql = "SELECT role FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                if (role.equalsIgnoreCase("admin")) {
                    dispose();
                    new AdminDashboard();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Access denied. Not an admin.");
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid email or password");
            }

            con.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}