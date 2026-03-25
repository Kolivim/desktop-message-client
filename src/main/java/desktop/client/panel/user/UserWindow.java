package desktop.client.panel.user;

import com.formdev.flatlaf.FlatDarkLaf;
import desktop.client.Client;
import desktop.client.dto.Contact;
import desktop.client.dto.MessageDto;
import desktop.client.dto.MessageUiDto;
import desktop.client.panel.dialog.ContactsDialog;
import desktop.client.panel.dialog.ProfileDialog;
import desktop.client.panel.chat.ChatPanel;
import desktop.client.util.Util;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;

@Slf4j
public class UserWindow extends JFrame {

    private JPanel navColumn;
    private JButton chatsNavButton;
    private JButton menuButton;


    private JPanel dialogsColumn;
    private JList<Contact> dialogList;
    private DefaultListModel<Contact> dialogListModel;
    private JTextField searchField;

    private JPanel chatColumn;

    private JPanel inputPanel;

    private Map<String, ChatPanel> chatPanels = new HashMap<>();

    private String currentChatUser = null;

    private JTextField messageField;

    private JButton sendButton;

    private JLabel chatTitleLabel;

    private JLabel chatStatusLabel;

    private JPanel slidePanel;
    private boolean slidePanelVisible = false;
    private int slidePanelWidth = 280;
    private javax.swing.Timer slideTimer;

    private JLayeredPane layeredPane;
    private JPanel mainContainer;

    private Client client;

    /** Имя пользователя */
    private String username;

    private Contact selectedContact;
    private Map<String, Long> lastMessageTime = new HashMap<>();
    private Map<String, String> lastMessagePreview = new HashMap<>();
    private List<String> onlineUsers = new ArrayList<>();
    private List<Contact> allContacts = new ArrayList<>();

    private List<Contact> fullDialogList = new ArrayList<>();

    private enum Tab { CHATS, CONTACTS, LOADS, PROFILE }
    private Tab currentTab = Tab.CHATS;


    public UserWindow(String username) {
        this.username = username;

        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            log.error("Ошибка инициализации FlatLaf, e: {}", e.getMessage());
        }

        setTitle("Telegram - " + username);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 500));

        initComponents();

        SwingUtilities.invokeLater(() -> {
            updateBounds();
        });

        setupWindowClosing();

    }


    private void initComponents() {

        int navWidth = 80;
        int dialogsWidth = 320;

        layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);

        mainContainer = new JPanel(null);
        mainContainer.setBackground(new Color(30, 30, 30));

        navColumn = createNavColumn();
        dialogsColumn = createDialogsColumn();
        chatColumn = createChatColumn();

        mainContainer.add(navColumn);
        mainContainer.add(dialogsColumn);
        mainContainer.add(chatColumn);

        createSlidePanel();

        layeredPane.add(mainContainer, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(slidePanel, JLayeredPane.POPUP_LAYER);

        add(layeredPane);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateBounds();
            }
        });

        updateActiveNavButton(chatsNavButton);
    }


    /** Обновляет список всех контактов (при получении с сервера) */
    public void onAllUsersListUpdated(List<String> allUsers) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            allContacts.clear();

            for (String user : allUsers) {
                if (!user.equals(username)) {
                    boolean isOnline = onlineUsers != null && onlineUsers.contains(user);
                    allContacts.add(new Contact(user, getAvatarText(user), isOnline));
                }
            }

            log.info("All contacts updated: {} contacts", allContacts.size());
        });

    }


    public void onUserStatusChanged(String user, boolean isOnline) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            List<String> newOnlineUsers = new ArrayList<>(onlineUsers);

            if (isOnline && !newOnlineUsers.contains(user)) {
                newOnlineUsers.add(user);
            } else if (!isOnline) {
                newOnlineUsers.remove(user);
            }

            this.onlineUsers = newOnlineUsers;

            for (int i = 0; i < dialogListModel.size(); i++) {

                Contact contact = dialogListModel.get(i);
                if (contact.getName().equals(user)) {
                    contact.setOnline(isOnline);
                    break;
                }

            }
            dialogList.repaint();

            for (Contact contact : allContacts) {

                if (contact.getName().equals(user)) {
                    contact.setOnline(isOnline);
                    break;
                }

            }

            if (selectedContact != null && selectedContact.getName().equals(user)) {
                chatStatusLabel.setText(isOnline ? "● Online" : "○ Offline");
                chatStatusLabel.setForeground(isOnline ? new Color(0, 255, 0) : new Color(150, 150, 150));
                messageField.setEnabled(isOnline);
                sendButton.setEnabled(isOnline);

                String statusMessage = isOnline ? " came online" : " went offline";
                onSystemMessage(user + statusMessage);
            }

        });

    }


    private void updateBounds() {
        log.info("startMethod");

        int navWidth = 80;
        int dialogsWidth = 320;
        int height = getContentPane().getHeight();
        int width = getContentPane().getWidth();

        mainContainer.setBounds(0, 0, width, height);
        navColumn.setBounds(0, 0, navWidth, height);
        dialogsColumn.setBounds(navWidth, 0, dialogsWidth, height);

        int chatWidth = width - navWidth - dialogsWidth;
        if (chatWidth < 200) chatWidth = 200;
        chatColumn.setBounds(navWidth + dialogsWidth, 0, chatWidth, height);

        if (chatColumn.getComponentCount() >= 3) {
            Component header = chatColumn.getComponent(0);
            Component center = chatColumn.getComponent(1);
            Component input = chatColumn.getComponent(2);

            int headerHeight = 65;
            int inputHeight = 65;
            int centerHeight = height - headerHeight - inputHeight;
            if (centerHeight < 0) centerHeight = 0;

            header.setBounds(0, 0, chatWidth, headerHeight);
            center.setBounds(0, headerHeight, chatWidth, centerHeight);
            input.setBounds(0, headerHeight + centerHeight, chatWidth, inputHeight);
        }

        int slideX = slidePanelVisible ? navWidth : navWidth - slidePanelWidth;
        slidePanel.setBounds(slideX, 0, slidePanelWidth, height);

        chatColumn.revalidate();
        chatColumn.repaint();
    }


    /** Создает выезжающую панель */
    private void createSlidePanel() {
        log.info("startMethod");

        slidePanel = new JPanel();
        slidePanel.setLayout(new BorderLayout());
        slidePanel.setBackground(new Color(30, 30, 30));
        slidePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(50, 50, 50)));

        /** Верхняя панель с информацией о пользователе (статичная) */
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setBackground(new Color(30, 30, 30));
        userInfoPanel.setBorder(new EmptyBorder(25, 20, 20, 20));

        /** Аватар */
        JLabel avatarLabel = new JLabel(getAvatarText(username));
        avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setPreferredSize(new Dimension(60, 60));
        avatarLabel.setMaximumSize(new Dimension(60, 60));
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(new Color(0, 162, 232));
        avatarLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        /** Имя пользователя */
        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);

        nameLabel.setMaximumSize(new Dimension(200, 30));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        userInfoPanel.add(avatarLabel);
        userInfoPanel.add(nameLabel);

        slidePanel.add(userInfoPanel, BorderLayout.NORTH);

        /** Центральная панель с кнопками меню (кликабельные) */
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(30, 30, 30));
        menuPanel.setBorder(new EmptyBorder(10, 0, 20, 0));

        /** Кнопка "Мой профиль" */
        JButton profileMenuItem = createMenuItem("Мой профиль", () -> {

            hideSlidePanel();

            SwingUtilities.invokeLater(() -> {
                new ProfileDialog(this, username).setVisible(true);
            });

        });

        profileMenuItem.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton contactsMenuItem = createMenuItem("Контакты", () -> {

            hideSlidePanel();

            SwingUtilities.invokeLater(() -> {

                client.requestAllUsers();

                new ContactsDialog(this, username, onlineUsers, allContacts, (contact) -> {
                    addToDialogList(contact);
                    loadChatWithContact(contact);
                    currentTab = Tab.CHATS;
                    refreshDialogList();
                }).setVisible(true);

            });

        });
        contactsMenuItem.setAlignmentX(Component.LEFT_ALIGNMENT);


        menuPanel.add(profileMenuItem);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(contactsMenuItem);

        menuPanel.add(Box.createVerticalGlue());
        slidePanel.add(menuPanel, BorderLayout.CENTER);

        slidePanel.setVisible(false);
    }


    private JButton createMenuItem(String text, Runnable action) {
        log.info("startMethod");

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(30, 30, 30));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(50, 50, 50));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(30, 30, 30));
            }

        });

        button.addActionListener(e -> action.run());

        return button;
    }

    /** Анимация панели */
    private void animateSlidePanel(boolean show) {
        log.warn("startMethod");

        if (slideTimer != null && slideTimer.isRunning()) slideTimer.stop();


        int targetX = show ? 80 : 80 - slidePanelWidth;
        int startX = slidePanel.getX();

        slideTimer = new javax.swing.Timer(5, e -> {

            int currentX = slidePanel.getX();
            int step = (targetX - startX) / 15;

            if (Math.abs(currentX - targetX) <= Math.abs(step)) {
                slidePanel.setBounds(targetX, 0, slidePanelWidth, getHeight());
                if (!show) {
                    slidePanel.setVisible(false);
                }
                slideTimer.stop();
                slidePanelVisible = show;

            } else {

                int newX = currentX + step;
                slidePanel.setBounds(newX, 0, slidePanelWidth, getHeight());
                if (!slidePanel.isVisible()) {
                    slidePanel.setVisible(true);
                }

            }
            repaint();

        });

        slideTimer.start();
    }


    private void showSlidePanel() {
        if (!slidePanelVisible) {
            animateSlidePanel(true);
        }
    }


    private void hideSlidePanel() {
        if (slidePanelVisible) {
            animateSlidePanel(false);
        }
    }


    private JPanel createNavColumn() {
        log.info("startMethod");

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(new Color(30, 30, 30));

        column.add(Box.createVerticalStrut(20));

        menuButton = createMenuButton();
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(menuButton);
        column.add(Box.createVerticalStrut(30));

        chatsNavButton = createNavButton("Личные");
        chatsNavButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(chatsNavButton);

        column.add(Box.createVerticalGlue());
        column.add(Box.createVerticalStrut(20));

        return column;
    }


    private JButton createMenuButton() {
        log.info("startMethod");

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);

                int width = getWidth();
                int height = getHeight();
                int barWidth = 20;
                int barHeight = 2;
                int spacing = 5;
                int startX = (width - barWidth) / 2;
                int startY = (height - (barHeight * 3 + spacing * 2)) / 2;

                g2.fillRect(startX, startY, barWidth, barHeight);
                g2.fillRect(startX, startY + barHeight + spacing, barWidth, barHeight);
                g2.fillRect(startX, startY + (barHeight + spacing) * 2, barWidth, barHeight);

            }

        };

        button.setPreferredSize(new Dimension(50, 50));
        button.setMaximumSize(new Dimension(50, 50));
        button.setMinimumSize(new Dimension(50, 50));
        button.setBackground(new Color(30, 30, 30));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            if (slidePanelVisible) {
                hideSlidePanel();
            } else {
                showSlidePanel();
            }
        });

        return button;
    }


    private JButton createNavButton(String tooltip) {
        log.info("startMethod");

        JButton button = new JButton(tooltip);
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(60, 50));
        button.setMaximumSize(new Dimension(60, 50));
        button.setMinimumSize(new Dimension(60, 50));
        button.setBackground(new Color(30, 30, 30));
        button.setMargin(new Insets(25, 0, 0, 0));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            currentTab = Tab.CHATS;
            showChatsView();
            updateActiveNavButton(button);
        });

        return button;
    }

    private void updateActiveNavButton(JButton activeButton) {
        if (chatsNavButton != null) {
            if (activeButton == chatsNavButton) {
                chatsNavButton.setBackground(new Color(0, 162, 232, 80));
            } else {
                chatsNavButton.setBackground(new Color(30, 30, 30));
            }
        }
    }


    private JPanel createDialogsColumn() {
        log.info("startMethod");

        JPanel column = new JPanel(new BorderLayout());
        column.setBackground(new Color(35, 35, 35));

        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(new EmptyBorder(12, 12, 8, 12));
        searchPanel.setBackground(new Color(35, 35, 35));

        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Поиск");
        searchField.setBackground(new Color(45, 45, 45));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterDialogs();
            }
        });

        searchPanel.add(searchField, BorderLayout.CENTER);
        column.add(searchPanel, BorderLayout.NORTH);

        dialogListModel = new DefaultListModel<>();
        dialogList = new JList<>(dialogListModel);
        dialogList.setCellRenderer(new DialogListRenderer());
        dialogList.setBackground(new Color(35, 35, 35));
        dialogList.setForeground(Color.WHITE);
        dialogList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dialogList.setBorder(null);
        dialogList.setFixedCellHeight(70);

        dialogList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedContact = dialogList.getSelectedValue();
                if (selectedContact != null && currentTab == Tab.CHATS) {
                    loadChatWithContact(selectedContact);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(dialogList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(35, 35, 35));
        column.add(scrollPane, BorderLayout.CENTER);

        return column;
    }


    private JPanel createChatColumn() {
        log.info("startMethod");

        JPanel column = new JPanel(null);
        column.setBackground(new Color(40, 40, 40));

        /** Заголовок */
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(45, 45, 45));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        chatTitleLabel = new JLabel("");
        chatTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chatTitleLabel.setForeground(Color.WHITE);

        chatStatusLabel = new JLabel("");
        chatStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chatStatusLabel.setForeground(new Color(150, 150, 150));

        headerPanel.add(chatTitleLabel, BorderLayout.WEST);
        headerPanel.add(chatStatusLabel, BorderLayout.EAST);
        column.add(headerPanel, BorderLayout.NORTH);

        /** До выбора диалога показывается пустая панель */
        JPanel emptyPanel = new JPanel();
        emptyPanel.setBackground(new Color(40, 40, 40));
        column.add(emptyPanel, BorderLayout.CENTER);

        /** Панель ввода */
        inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(new EmptyBorder(12, 15, 12, 15));
        inputPanel.setBackground(new Color(55, 55, 55));

        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBackground(new Color(55, 55, 55));
        messageField.setForeground(Color.WHITE);
        messageField.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        messageField.setEnabled(false);

        messageField.putClientProperty("JTextField.placeholderText", "Сообщение...");


        sendButton = new JButton();
        sendButton.setIcon(createTriangleIcon(48, new Color(0, 162, 232)));
        sendButton.setBorderPainted(false);
        sendButton.setFocusPainted(false);
        sendButton.setContentAreaFilled(false);
        sendButton.setPreferredSize(new Dimension(64, 64));
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendButton.setEnabled(false);
        sendButton.setToolTipText("Отправить сообщение");

        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        column.add(inputPanel, BorderLayout.SOUTH);

        return column;
    }


    private Icon createTriangleIcon(int size, Color color) {
        log.info("startMethod");

        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int[] xPoints = {size / 2, size - size / 3, size / 3};
        int[] yPoints = {size / 3, size - size / 3, size - size / 3};

        int[] xPointsRight = {size / 3, size - size / 3, size / 3};
        int[] yPointsRight = {size / 3, size / 2, size - size / 3};

        g2.setColor(color);
        g2.fillPolygon(xPointsRight, yPointsRight, 3);
        g2.dispose();

        return new ImageIcon(image);
    }


    public void onMessageReceived(String message) {
        log.info("startMethod, message: {}", message);

        SwingUtilities.invokeLater(() -> {

            String sender = message.split(":")[0];
            String content = message.substring(message.indexOf(":") + 1);

            lastMessageTime.put(sender, System.currentTimeMillis());
            lastMessagePreview.put(sender, content);

            if (currentTab == Tab.CHATS) sortDialogList();

            ChatPanel chatPanel = chatPanels.computeIfAbsent(sender, k -> new ChatPanel());

            MessageDto messageDto = new MessageDto();
            messageDto.setMessage(content);
            messageDto.setDate(LocalDateTime.now());

            MessageUiDto uiDto = new MessageUiDto(username, messageDto, sender);

            chatPanel.addMessage(uiDto);

            if (currentChatUser != null && currentChatUser.equals(sender)) chatPanel.updateRenderer();


            boolean exists = fullDialogList.stream().anyMatch(c -> c.getName().equals(sender));

            if (!exists) {
                boolean isOnline = onlineUsers.contains(sender);
                Contact newContact = new Contact(sender, getAvatarText(sender), isOnline);
                fullDialogList.add(newContact);
                updateDialogListModel();
            }

        });

    }


    public void onMessageSent(String message) {
        log.info("startMethod");

        /** Логируется подтверждение отправки */
        SwingUtilities.invokeLater(() -> {
            if (currentChatUser != null && message.startsWith(currentChatUser + ":")) {
                String msgText = message.substring(message.indexOf(":") + 1);
                log.debug("Сообщение подтверждено сервером: {} -> {}", currentChatUser, msgText);
            }
        });

    }


    public void onSystemMessage(String message) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            log.info("Получено SYS сообщение: {}", message);

            String timestamp = Util.getTimeFormat().format(new Date());

            MessageDto messageDto = new MessageDto();
            messageDto.setMessage(message);

            MessageUiDto uiDto = new MessageUiDto(username, messageDto, "SYS");

        });

    }


    private JScrollPane getChatPanel(String username) {
        log.info("startMethod, username: {}", username);

        ChatPanel chatPanel = chatPanels.computeIfAbsent(username, k -> new ChatPanel());

        return chatPanel.getScrollPane();
    }


    private void showChatsView() {
        refreshDialogList();
        if (selectedContact == null && dialogListModel.size() > 0) {
            dialogList.setSelectedIndex(0);
        }
    }


    private void refreshDialogList() {
        sortDialogList();
        dialogList.repaint();
    }


    private void updateDialogListModel() {

        String searchText = searchField.getText().trim().toLowerCase();
        List<Contact> filtered = new ArrayList<>();
        for (Contact contact : fullDialogList) {
            if (searchText.isEmpty() || contact.getName().toLowerCase().contains(searchText)) {
                filtered.add(contact);
            }
        }

        filtered.sort((c1, c2) -> {
            long t1 = lastMessageTime.getOrDefault(c1.getName(), 0L);
            long t2 = lastMessageTime.getOrDefault(c2.getName(), 0L);
            return Long.compare(t2, t1);
        });
        dialogListModel.clear();
        for (Contact contact : filtered) {
            dialogListModel.addElement(contact);
        }
    }


    private void sortDialogList() {
        log.info("startMethod");

        List<Contact> sorted = new ArrayList<>();
        for (int i = 0; i < dialogListModel.size(); i++) {
            sorted.add(dialogListModel.get(i));
        }

        sorted.sort((c1, c2) -> {
            long t1 = lastMessageTime.getOrDefault(c1.getName(), 0L);
            long t2 = lastMessageTime.getOrDefault(c2.getName(), 0L);
            return Long.compare(t2, t1);
        });

        dialogListModel.clear();
        for (Contact contact : sorted) {
            dialogListModel.addElement(contact);
        }

    }


    private void filterDialogs() {
        updateDialogListModel();
    }


    private void loadChatWithContact(Contact contact) {
        log.info("startMethod, contact: {}", contact);

        String contactName = contact.getName();
        currentChatUser = contactName;

        chatTitleLabel.setText(contactName);

        boolean isOnline = onlineUsers.contains(contactName);
        chatStatusLabel.setText(isOnline ? "● Online" : "○ Offline");
        chatStatusLabel.setForeground(isOnline ? new Color(0, 255, 0) : new Color(150, 150, 150));

        /** Получает или создаёт ChatPanel для контакта с именем contactName */
        ChatPanel chatPanel = chatPanels.computeIfAbsent(contactName, k -> new ChatPanel());

        if (chatColumn.getComponentCount() > 1) {
            Component oldCenter = chatColumn.getComponent(1);
            if (oldCenter != null && !(oldCenter instanceof JPanel && oldCenter == inputPanel)) {
                chatColumn.remove(oldCenter);
            }
        }

        chatColumn.add(chatPanel.getScrollPane(), 1);

        if (chatColumn.getComponentCount() > 2) {
            Component currentInput = chatColumn.getComponent(2);
            if (currentInput != inputPanel) {
                chatColumn.remove(currentInput);
                chatColumn.add(inputPanel, 2);
            }
        }

        chatColumn.revalidate();
        chatColumn.repaint();

        updateBounds();

        messageField.setEnabled(isOnline);
        sendButton.setEnabled(isOnline);
        messageField.requestFocus();
    }


    private String getAvatarText(String name) {
        if (name == null || name.isEmpty()) return "?";
        return name.substring(0, 1).toUpperCase();
    }


    private void sendMessage() {
        log.info("startMethod");

        String message = messageField.getText().trim();

        if (!message.isEmpty() && client != null && client.isConnected() && currentChatUser != null) {

            /** Отправляет на сервер */
            client.sendMessage(currentChatUser + ":" + message);

            /** Локально добавляет сообщение в чат */
            ChatPanel chatPanel = chatPanels.get(currentChatUser);

            if (chatPanel != null) {

                MessageDto messageDto = new MessageDto();
                messageDto.setMessage(message);
                messageDto.setDate(LocalDateTime.now());

                MessageUiDto uiDto = new MessageUiDto(username, messageDto, username);
                chatPanel.addMessage(uiDto);

            }


            /** Обновляет предпросмотр и время для списка диалогов */
            lastMessageTime.put(currentChatUser, System.currentTimeMillis());
            lastMessagePreview.put(currentChatUser, message);


            /** Сортирует список диалогов */
            if (currentTab == Tab.CHATS) sortDialogList();


            /** Очищает поле ввода */
            messageField.setText("");
            messageField.requestFocus();

            log.info("Сообщение отправлено пользователю {}: {}", currentChatUser, message);

        } else {

            if (message.isEmpty()) {
                log.warn("Попытка отправить пустое сообщение");
            } else if (client == null || !client.isConnected()) {
                log.warn("Нет подключения к серверу");
                onSystemMessage("Нет подключения к серверу. Сообщение не отправлено.");
            } else if (currentChatUser == null) {
                log.warn("Не открыт чат для отправки сообщения");
                onSystemMessage("Выберите чат для отправки сообщения");
            }

        }

    }


    private void setupWindowClosing() {

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                if (client != null) {
                    client.disconnect();
                }
                dispose();
                System.exit(0);

            }

        });

    }


    public void setClient(Client client) {
        this.client = client;
    }


    public void onUserListUpdated(List<String> users) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            this.onlineUsers = new ArrayList<>(users);
            log.info("onUserListUpdated: onlineUsers = {}", this.onlineUsers);


            for (int i = 0; i < dialogListModel.size(); i++) {
                dialogListModel.get(i).setOnline(this.onlineUsers.contains(dialogListModel.get(i).getName()));
            }
            dialogList.repaint();

            for (Contact contact : allContacts) {
                contact.setOnline(this.onlineUsers.contains(contact.getName()));
            }

            if (selectedContact != null) {
                boolean isOnline = this.onlineUsers.contains(selectedContact.getName());
                chatStatusLabel.setText(isOnline ? "● Online" : "○ Offline");
                chatStatusLabel.setForeground(isOnline ? new Color(0, 255, 0) : new Color(150, 150, 150));
                messageField.setEnabled(isOnline);
                sendButton.setEnabled(isOnline);
            }

        });

    }


    public void onConnectionStatusChanged(boolean connected) {
        log.info("startMethod");

        SwingUtilities.invokeLater(() -> {

            if (!connected) {
                messageField.setEnabled(false);
                sendButton.setEnabled(false);
                onSystemMessage("Disconnected from server");
            } else {
                onSystemMessage("Connected to server");
            }

        });

    }


    /** Список диалогов */
    private class DialogListRenderer extends JPanel implements ListCellRenderer<Contact> {
        private JLabel avatarLabel;
        private JLabel nameLabel;
        private JLabel previewLabel;
        private JLabel timeLabel;

        public DialogListRenderer() {

            setLayout(new BorderLayout(12, 5));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            setOpaque(true);

            avatarLabel = new JLabel();
            avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            avatarLabel.setForeground(Color.WHITE);
            avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
            avatarLabel.setPreferredSize(new Dimension(45, 45));
            avatarLabel.setOpaque(true);
            avatarLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 3));
            centerPanel.setOpaque(false);

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

            previewLabel = new JLabel();
            previewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            previewLabel.setForeground(new Color(130, 130, 130));

            timeLabel = new JLabel();
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            timeLabel.setForeground(new Color(110, 110, 110));
            timeLabel.setVerticalAlignment(SwingConstants.TOP);

            centerPanel.add(nameLabel);
            centerPanel.add(previewLabel);

            add(avatarLabel, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
            add(timeLabel, BorderLayout.EAST);

        }


        @Override
        public Component getListCellRendererComponent(JList<? extends Contact> list, Contact contact,
                                                      int index, boolean isSelected, boolean cellHasFocus) {

            avatarLabel.setText(contact.getAvatar());
            nameLabel.setText(contact.getName());
            nameLabel.setForeground(contact.isOnline() ? Color.WHITE : new Color(150, 150, 150));

            String preview = lastMessagePreview.getOrDefault(contact.getName(), "Сообщений нет");
            if (preview.length() > 40) preview = preview.substring(0, 37) + "...";

            previewLabel.setText(preview);

            Long lastTime = lastMessageTime.get(contact.getName());
            timeLabel.setText(lastTime != null ? formatTime(lastTime) : "");

            avatarLabel.setBackground(contact.isOnline() ? new Color(0, 162, 232) : new Color(70, 70, 70));

            if (isSelected) {
                setBackground(new Color(0, 162, 232, 50));
            } else {
                setBackground(new Color(35, 35, 35));
            }

            return this;
        }

        private String formatTime(long timestamp) {
            Date date = new Date(timestamp);
            Date now = new Date();
            if (date.getDate() == now.getDate() && date.getMonth() == now.getMonth()) {
                return new SimpleDateFormat("HH:mm").format(date);
            } else {
                return new SimpleDateFormat("dd.MM").format(date);
            }
        }
    }


    public String getCurrentUsername() {
        return this.username;
    }


    private void addToDialogList(Contact contact) {
        for (Contact c : fullDialogList) {
            if (c.getName().equals(contact.getName())) return;
        }
        fullDialogList.add(contact);
        updateDialogListModel();
    }

}