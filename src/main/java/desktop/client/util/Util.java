package desktop.client.util;

import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class Util {


    public static String getTime(LocalDateTime dateTime) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String timeString = dateTime.format(formatter);

        return timeString;
    }


    public static SimpleDateFormat getTimeFormat() {
        return new SimpleDateFormat("HH:mm");
    }


    /** Создает иконку пользователя (в виде круга с буквой) */
    public static ImageIcon createUserIconOld(String text, int size) {
        log.info("startMethod");

        int width = size;
        int height = size;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(new Color(0, 162, 232));
        g2.fillOval(0, 0, width, height);

        g2.setColor(new Color(255, 255, 255, 100));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(1, 1, width - 2, height - 2);

        g2.setColor(Color.WHITE);
        Font font = new Font("Segoe UI", Font.BOLD, size * 2 / 3);
        g2.setFont(font);

        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        int x = (width - textWidth) / 2;
        int y = (height + textHeight) / 2 - fm.getDescent();

        g2.drawString(text, x, y);

        g2.dispose();

        return new ImageIcon(image);
    }


    /**
     * Создает иконку пользователя (в виде круга с буквой)
     * @param text текст для отображения (обычно первая буква имени)
     * @param size размер иконки в пикселях
     * @return ImageIcon с круглой иконкой на прозрачном фоне
     */
    public static ImageIcon createUserIcon2(String text, int size) {
        log.info("startMethod");

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        try {

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);

            g2.setComposite(AlphaComposite.Clear);
            g2.fillRect(0, 0, size, size);
            g2.setComposite(AlphaComposite.SrcOver);

            int diameter = size;
            int x = 0;
            int y = 0;

            GradientPaint gradient = new GradientPaint(
                    x, y, new Color(0, 162, 232),
                    x + diameter, y + diameter, new Color(0, 120, 200)
            );
            g2.setPaint(gradient);
            g2.fillOval(x, y, diameter, diameter);

            g2.setColor(new Color(0, 0, 0, 30));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(x + 1, y + 1, diameter - 2, diameter - 2);

            g2.setColor(new Color(255, 255, 255, 80));
            g2.setStroke(new BasicStroke(2));
            g2.drawArc(x + 2, y + 2, diameter - 4, diameter - 4, 45, 90);

            g2.setColor(Color.WHITE);

            int fontSize;
            if (text.length() > 2) {
                fontSize = size * 2 / 5;
            } else if (text.length() > 1) {
                fontSize = size * 3 / 5;
            } else {
                fontSize = size * 2 / 3;
            }

            Font font = new Font("Segoe UI", Font.BOLD, fontSize);
            g2.setFont(font);

            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();
            int xPos = (size - textWidth) / 2;
            int yPos = (size + textHeight) / 2 - fm.getDescent();

            g2.setColor(new Color(0, 0, 0, 30));
            g2.drawString(text, xPos + 1, yPos + 1);

            g2.setColor(Color.WHITE);
            g2.drawString(text, xPos, yPos);

        } finally {
            g2.dispose();
        }

        Image scaledImage = image.getScaledInstance(size, size, Image.SCALE_SMOOTH);

        return new ImageIcon(scaledImage);
    }


    /**
     * Создает иконку пользователя (в виде круга с буквой) с высоким качеством
     * @param text текст для отображения (обычно первая буква имени)
     * @param size размер иконки в пикселях
     * @return ImageIcon с круглой иконкой
     */
    public static ImageIcon createUserIcon(String text, int size) {
        log.info("startMethod");

        int renderSize = size * 4;
        BufferedImage image = new BufferedImage(renderSize, renderSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        try {

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_ENABLE);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            g2.setComposite(AlphaComposite.Clear);
            g2.fillRect(0, 0, renderSize, renderSize);
            g2.setComposite(AlphaComposite.SrcOver);

            int diameter = renderSize;
            int x = 0;
            int y = 0;

            GradientPaint gradient = new GradientPaint(
                    x, y, new Color(0, 162, 232),
                    x + diameter, y + diameter, new Color(0, 100, 180)
            );
            g2.setPaint(gradient);
            g2.fillOval(x, y, diameter, diameter);

            g2.setColor(new Color(0, 0, 0, 60));
            g2.setStroke(new BasicStroke(renderSize / 30f));
            g2.drawOval(x + 1, y + 1, diameter - 2, diameter - 2);

            g2.setColor(new Color(255, 255, 255, 120));
            g2.setStroke(new BasicStroke(renderSize / 40f));
            g2.drawArc(x + renderSize / 6, y + renderSize / 8,
                    renderSize * 2 / 3, renderSize / 2, 45, 90);

            g2.setColor(Color.WHITE);

            int fontSize;
            if (text.length() > 2) {
                fontSize = renderSize * 2 / 5;
            } else if (text.length() > 1) {
                fontSize = renderSize * 3 / 5;
            } else {
                fontSize = renderSize * 2 / 3;
            }

            Font font = new Font("Segoe UI", Font.BOLD, fontSize);
            g2.setFont(font);

            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();
            int xPos = (renderSize - textWidth) / 2;
            int yPos = (renderSize + textHeight) / 2 - fm.getDescent();

            g2.setColor(new Color(0, 0, 0, 80));
            g2.drawString(text, xPos + 2, yPos + 2);

            g2.setColor(Color.WHITE);
            g2.drawString(text, xPos, yPos);

        } finally {
            g2.dispose();
        }

        BufferedImage finalImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D finalG2 = finalImage.createGraphics();

        try {
            finalG2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            finalG2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            finalG2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            finalG2.drawImage(image, 0, 0, size, size, null);
        } finally {
            finalG2.dispose();
        }

        return new ImageIcon(finalImage);
    }


}
