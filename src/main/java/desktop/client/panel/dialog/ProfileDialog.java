package desktop.client.panel.dialog;

import desktop.client.util.Util;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;

@Slf4j
public class ProfileDialog extends JDialog {

    public ProfileDialog(JFrame parent, String username) {
        super(parent, "Мой профиль", true);
        setSize(400, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 30));

        initComponents(username);
    }

    private void initComponents(String username) {
        log.info("startMethod");

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        ImageIcon avatarIcon = Util.createUserIcon(getAvatarText(username), 100);
        JLabel avatarLabel = new JLabel(avatarIcon);
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatarLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel statusLabel = new JLabel("● Online");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(new Color(0, 255, 0));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel idLabel = new JLabel("@" + username);
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        idLabel.setForeground(new Color(150, 150, 150));
        idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        idLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel phoneLabel = new JLabel("+7 XXX XXX-XX-XX");
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        phoneLabel.setForeground(new Color(150, 150, 150));
        phoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(avatarLabel);
        panel.add(nameLabel);
        panel.add(statusLabel);
        panel.add(idLabel);
        panel.add(phoneLabel);
        panel.add(Box.createVerticalGlue());

        JButton closeButton = new JButton("Закрыть");
        closeButton.setBackground(new Color(0, 162, 232));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(30, 30, 30));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        buttonPanel.add(closeButton);

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }


    private String getAvatarText(String name) {
        if (name == null || name.isEmpty()) return "?";
        return name.substring(0, 1).toUpperCase();
    }


}