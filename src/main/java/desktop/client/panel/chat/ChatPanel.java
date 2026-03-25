package desktop.client.panel.chat;

import desktop.client.dto.MessageDto;
import desktop.client.dto.MessageUiDto;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
public class ChatPanel {

    private List<MessageUiDto> messageList;

    private DefaultListModel<MessageUiDto> messageListModel;

    private JList<MessageUiDto> messageJList;

    private JScrollPane scrollPane;


    public ChatPanel() {
        this.messageList = new ArrayList<>();
        this.messageListModel = new DefaultListModel<>();
        this.messageJList = new JList<>(messageListModel);
        initList();
    }


    private void initList() {
        log.info("startMethod");

        messageJList.setBackground(new Color(40, 40, 40));
        messageJList.setForeground(Color.WHITE);
        messageJList.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        messageJList.setCellRenderer(new MessageListRenderer());

        messageJList.setSelectionForeground(null);
        messageJList.setSelectionBackground(null);
        messageJList.setFocusable(false);

        scrollPane = new JScrollPane(messageJList);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(null);
        scrollPane.setMinimumSize(new Dimension(0, 0));
        scrollPane.getViewport().setBackground(new Color(40, 40, 40));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    }


    public void addMessage(MessageUiDto message) {
        log.info("startMethod");

        messageList.add(message);
        messageListModel.addElement(message);

        if (messageJList != null && messageListModel.getSize() > 0) {
            messageJList.ensureIndexIsVisible(messageListModel.getSize() - 1);
        }

    }


    public void clearMessages() {
        log.info("startMethod");
        messageList.clear();
        messageListModel.clear();
    }


    public void loadHistory(List<String> history, String currentUsername) {
        log.info("startMethod");

        clearMessages();
        for (String msg : history) {
            MessageUiDto uiDto = parseMessage(msg, currentUsername);
            if (uiDto != null) {
                addMessage(uiDto);
            }
        }

    }


    private MessageUiDto parseMessage(String msg, String currentUsername) {
        log.info("startMethod");

        try {

            if (msg == null || msg.isEmpty()) return null;

            String timestamp = "";
            String sender = "";
            String content = msg;

            if (msg.startsWith("[") && msg.contains("]")) {
                int endIdx = msg.indexOf("]");
                timestamp = msg.substring(1, endIdx);
                content = msg.substring(endIdx + 2);
            }

            if (content.contains(":")) {
                sender = content.substring(0, content.indexOf(":"));
                content = content.substring(content.indexOf(":") + 2);
            }

            boolean isFromCurrentUser = currentUsername.equals(sender);

            MessageDto messageDto = new MessageDto();
            messageDto.setMessage(content);
            messageDto.setDate(LocalDateTime.now());

            return new MessageUiDto(null, messageDto, currentUsername);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }


    public JScrollPane getScrollPane() {
        return scrollPane;
    }


    public void updateRenderer() {
        if (messageJList != null) {
            messageJList.repaint();
        }
    }


}