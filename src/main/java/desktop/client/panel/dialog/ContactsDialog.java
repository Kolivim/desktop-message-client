package desktop.client.panel.dialog;

import desktop.client.dto.Contact;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class ContactsDialog extends JDialog {

    private List<String> onlineUsers;
    private List<Contact> allContacts;
    private String currentUsername;
    private Consumer<Contact> onContactSelected;

    private DefaultListModel<Contact> contactsModel;
    private JList<Contact> contactsList;

    public ContactsDialog(JFrame parent, String currentUsername,
                          List<String> onlineUsers, List<Contact> allContacts,
                          Consumer<Contact> onContactSelected) {

        super(parent, "Контакты", true);
        this.currentUsername = currentUsername;
        this.onlineUsers = onlineUsers;
        this.allContacts = allContacts;
        this.onContactSelected = onContactSelected;

        setSize(350, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 30));

        initComponents();
    }


    public void updateUserStatus(String user, boolean isOnline) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            for (int i = 0; i < contactsModel.size(); i++) {
                Contact contact = contactsModel.get(i);
                if (contact.getName().equals(user)) {
                    contact.setOnline(isOnline);
                    contactsList.repaint();
                    break;
                }
            }

        });

    }


    private void initComponents() {
        log.info("startMethod");

        JLabel titleLabel = new JLabel("Контакты");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(20, 20, 10, 20));
        add(titleLabel, BorderLayout.NORTH);

        contactsModel = new DefaultListModel<>();

        if (allContacts != null) {
            for (Contact contact : allContacts) {
                if (!contact.getName().equals(currentUsername)) {
                    boolean isOnline = onlineUsers != null && onlineUsers.contains(contact.getName());
                    contact.setOnline(isOnline);
                    contactsModel.addElement(contact);
                }
            }
        }

        contactsList = new JList<>(contactsModel);
        contactsList.setBackground(new Color(30, 30, 30));
        contactsList.setForeground(Color.WHITE);
        contactsList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contactsList.setCellRenderer(new ContactListRenderer());

        contactsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Contact selected = contactsList.getSelectedValue();
                if (selected != null) {
                    if (onContactSelected != null) {
                        onContactSelected.accept(selected);
                    }
                    dispose();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(contactsList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(30, 30, 30));
        add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Закрыть");
        closeButton.setBackground(new Color(0, 162, 232));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(30, 30, 30));
        buttonPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }


    private class ContactListRenderer extends JPanel implements ListCellRenderer<Contact> {

        private JLabel iconLabel;
        private JLabel nameLabel;


        public ContactListRenderer() {

            setLayout(new BorderLayout());
            setOpaque(true);
            setBorder(new EmptyBorder(10, 20, 10, 20));


            iconLabel = new JLabel();
            iconLabel.setPreferredSize(new Dimension(12, 12));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);


            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));


            add(iconLabel, BorderLayout.WEST);
            add(nameLabel, BorderLayout.CENTER);
        }


        @Override
        public Component getListCellRendererComponent(JList<? extends Contact> list, Contact contact,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            log.info("startMethod");

            boolean isOnline = contact.isOnline();

            iconLabel.setIcon(createStatusIcon(isOnline));

            nameLabel.setText(contact.getName());
            nameLabel.setForeground(isOnline ? Color.WHITE : new Color(150, 150, 150));

            if (isSelected) {
                setBackground(new Color(0, 162, 232, 80));
            } else {
                setBackground(new Color(30, 30, 30));
            }

            return this;
        }


        private Icon createStatusIcon(boolean isOnline) {
            log.info("startMethod");

            int size = 10;

            if (isOnline) {
                return createSolidCircleIcon(new Color(0, 255, 0));                                             /** Зеленый заполненный */
            } else {
                return createHollowCircleIcon(new Color(120, 120, 120));                                        /** Серый полый */
            }

        }


        /** Создает заполненный круг */
        private Icon createSolidCircleIcon(Color color) {
            log.info("startMethod");

            int size = 10;

            java.awt.image.BufferedImage image =
                    new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);

            Graphics2D g2 = image.createGraphics();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, size, size);
            g2.dispose();

            return new ImageIcon(image);
        }


        private Icon createHollowCircleIcon(Color color) {
            log.info("startMethod");

            int size = 10;

            java.awt.image.BufferedImage image =
                    new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);

            Graphics2D g2 = image.createGraphics();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(0, 0, size - 1, size - 1);

            g2.dispose();

            return new ImageIcon(image);
        }

    }

}