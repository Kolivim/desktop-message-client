package desktop.client;

import com.formdev.flatlaf.FlatDarkLaf;
import desktop.client.panel.user.UserWindow;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;

@Slf4j
public class LoginWindow extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;

    public LoginWindow() {

        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            System.err.println("Ошибка инициализации FlatLaf: " + e.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        setTitle("Telegram Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        log.info("startMethod");

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Telegram", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 162, 232));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(15);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 162, 232));
        exitButton = new JButton("Exit");

        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        JPanel hintPanel = new JPanel();
        hintPanel.setLayout(new BoxLayout(hintPanel, BoxLayout.Y_AXIS));
        hintPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 10, 30));

        JLabel hintLabel = new JLabel("Test accounts:", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        JLabel accountsLabel = new JLabel("alice / 123  |  bob / 123  |  charlie / 123",
                SwingConstants.CENTER);
        accountsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        accountsLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        hintPanel.add(hintLabel);
        hintPanel.add(accountsLabel);

        add(hintPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> attemptLogin());
        exitButton.addActionListener(e -> System.exit(0));
        usernameField.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
    }


    private void attemptLogin() {
        log.info("startMethod");

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Connecting...");

        new Thread(() -> {

            UserWindow userWindow = new UserWindow(username);


            Client client = new Client("localhost", 12345, username, password,
                    userWindow::onMessageReceived,
                    userWindow::onSystemMessage,
                    userWindow::onUserListUpdated,
                    userWindow::onAllUsersListUpdated,
                    userWindow::onConnectionStatusChanged,
                    userWindow::onMessageSent,
                    userWindow::onUserStatusChanged
            );

            SwingUtilities.invokeLater(() -> {
                if (client.isConnected()) {
                    userWindow.setClient(client);
                    userWindow.setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid username or password.\nPlease check your credentials.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                    passwordField.setText("");
                }
            });
        }).start();

    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }


}