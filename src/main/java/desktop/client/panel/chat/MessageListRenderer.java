package desktop.client.panel.chat;

import desktop.client.dto.MessageUiDto;
import desktop.client.util.Util;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@Slf4j
public class MessageListRenderer extends JPanel implements ListCellRenderer<MessageUiDto> {

    private JTextArea messageLabel;

    private JLabel dateLabel;

    private JPanel bubblePanel;

    private Color ownMessageColor;

    private Color otherMessageColor;


    public MessageListRenderer() {
        log.info("startMethod");

        setLayout(new BorderLayout());
        setOpaque(true);
        setBorder(new EmptyBorder(5, 10, 5, 10));

        ownMessageColor = new Color(58, 58, 58);
        otherMessageColor = new Color(69, 69, 69);


        bubblePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);

            }
        };
        bubblePanel.setLayout(new BoxLayout(bubblePanel, BoxLayout.Y_AXIS));
        bubblePanel.setOpaque(false);

        JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        textPanel.setOpaque(false);
        messageLabel = new JTextArea();
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setLineWrap(true);
        messageLabel.setWrapStyleWord(true);
        messageLabel.setEditable(false);
        messageLabel.setOpaque(false);
        messageLabel.setForeground(Color.WHITE);
        textPanel.add(messageLabel);

        /** Дата : */
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dateLabel.setForeground(new Color(150, 150, 150));

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        datePanel.setOpaque(false);
        datePanel.add(dateLabel);

        bubblePanel.add(textPanel, BorderLayout.CENTER);
        bubblePanel.add(datePanel, BorderLayout.EAST);

        add(bubblePanel);

        log.info("endMethod");
    }


    @Override
    public Component getListCellRendererComponent(JList<? extends MessageUiDto> list, MessageUiDto messageUiDto,
                                                  int index, boolean isSelected, boolean cellHasFocus) {
        log.info("startMethod");

        if (messageUiDto == null) {
            return this;
        }

        String messageText = messageUiDto.getMessageDto() != null ? messageUiDto.getMessageDto().getMessage() : "";

        messageLabel.setText(messageText);
        dateLabel.setText(messageUiDto.getMessageDto().getDate() == null ? ""
                : Util.getTime(messageUiDto.getMessageDto().getDate()));


        int listWidth = list.getWidth();
        if (listWidth <= 0) listWidth = 400;


        int maxBubbleWidth = (int) (listWidth * 0.8);
        if (maxBubbleWidth < 200) maxBubbleWidth = 200;


        FontMetrics fm = messageLabel.getFontMetrics(messageLabel.getFont());
        int textWidth = fm.stringWidth(messageText);

        /** Отступы внутри плашки сообщения (12px слева + 12px справа) */
        int horizontalPadding = 24;

        int actualBubbleWidth;
        int lines = 1;

        int availableWidthForText = maxBubbleWidth - horizontalPadding;

        if (textWidth > availableWidthForText) {
            actualBubbleWidth = maxBubbleWidth;

            int charsPerLine = availableWidthForText / Math.max(1, fm.charWidth('W'));
            lines = (int) Math.ceil((double) messageText.length() / charsPerLine);
            lines = Math.max(1, lines);

        } else {
            actualBubbleWidth = textWidth + horizontalPadding;
            lines = 1;
        }

        int textAreaWidth = actualBubbleWidth;

        /** Создаем временную JTextArea для точного расчета высоты с учетом переноса */
        JTextArea tempArea = new JTextArea(messageText);
        tempArea.setFont(messageLabel.getFont());
        tempArea.setLineWrap(true);
        tempArea.setWrapStyleWord(true);

        /** Устанавливаем ширину текста (без отступов) */
        tempArea.setSize(new Dimension(availableWidthForText, Short.MAX_VALUE));
        int preferredHeight = tempArea.getPreferredSize().height;

        /** Получает реальное количество строк */
        FontMetrics fmTemp = tempArea.getFontMetrics(tempArea.getFont());
        int singleLineHeight = fmTemp.getHeight();
        lines = preferredHeight / singleLineHeight;
        if (lines <= 0) lines = 1;

        int verticalPadding;
        int strutHeight;

        if (lines == 1) {
            verticalPadding = 12;
            strutHeight = 6;
        } else {
            verticalPadding = 6;
            strutHeight = 3;
        }

        bubblePanel.setBorder(new EmptyBorder(verticalPadding, 12, verticalPadding, 12));


        Component[] components = bubblePanel.getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof Box.Filler) {
                bubblePanel.remove(i);
                break;
            }
        }

        if (strutHeight > 0) bubblePanel.add(Box.createVerticalStrut(strutHeight), 1);

        messageLabel.setSize(new Dimension(textAreaWidth, Short.MAX_VALUE));
        messageLabel.setPreferredSize(new Dimension(textAreaWidth, preferredHeight));
        messageLabel.setMaximumSize(new Dimension(textAreaWidth, preferredHeight + 10));


        setBackground(new Color(0, 0, 0, 0));
        if (messageUiDto.isUserAuthor()) {

            /** Свои сообщения - выравниваем справа **/
            bubblePanel.setBackground(ownMessageColor);
            messageLabel.setForeground(new Color(0, 162, 232));

            setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            removeAll();
            add(bubblePanel);

            bubblePanel.setMaximumSize(null);

        } else {

            /** Сообщения других пользователей - выравниваем слева **/
            bubblePanel.setBackground(otherMessageColor);
            messageLabel.setForeground(Color.WHITE);

            setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
            removeAll();
            add(bubblePanel);

            bubblePanel.setMaximumSize(null);

        }


        /** Пересчитывает размеры **/
        revalidate();
        repaint();

        return this;
    }

}