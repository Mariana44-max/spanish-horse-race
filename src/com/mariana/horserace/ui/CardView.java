package com.mariana.horserace.ui;

import com.mariana.horserace.model.Card;
import com.mariana.horserace.model.Suit;

import javax.swing.*;
import java.awt.*;

public class CardView extends JPanel {

    private Card card;
    private boolean faceDown = true;
    private boolean highlight = false;

    public CardView() {
        setPreferredSize(new Dimension(90, 130));
        setOpaque(false);
    }

    public void setFaceDown(boolean faceDown) {
        this.faceDown = faceDown;
        repaint();
    }

    public void setCard(Card card) {
        this.card = card;
        repaint();
    }

    public void setHighlight(boolean highlight) {
        this.highlight = highlight;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Sombra
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(6, 6, w - 12, h - 12, 18, 18);

        // Fondo carta
        g2.setColor(faceDown ? new Color(28, 70, 140) : Color.WHITE);
        g2.fillRoundRect(2, 2, w - 12, h - 12, 18, 18);

        // Borde
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(highlight ? new Color(255, 215, 0) : new Color(90, 90, 90));
        g2.drawRoundRect(2, 2, w - 12, h - 12, 18, 18);

        if (faceDown) {
            drawBackPattern(g2, w, h);
        } else {
            drawFront(g2, w, h);
        }

        g2.dispose();
    }

    private void drawBackPattern(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(255, 255, 255, 35));
        for (int y = 18; y < h - 20; y += 16) {
            for (int x = 14; x < w - 20; x += 16) {
                g2.fillOval(x, y, 7, 7);
            }
        }
        g2.setColor(new Color(255, 255, 255, 180));
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString("🂠", w / 2 - 9, h / 2 + 6);
    }

    private void drawFront(Graphics2D g2, int w, int h) {
        if (card == null) return;

        Color suitColor = suitColor(card.getSuit());
        String suitIcon = suitIcon(card.getSuit());
        String rank = card.getRankName();

        g2.setColor(suitColor);

        // Esquina sup izq
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString(rank, 14, 28);
        g2.drawString(suitIcon, 14, 48);

        // Centro grande
        g2.setFont(new Font("Arial", Font.BOLD, 42));
        g2.drawString(suitIcon, w / 2 - 18, h / 2 + 18);

        // Esquina inf der
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        int tw = g2.getFontMetrics().stringWidth(rank);
        g2.drawString(rank, w - 18 - tw, h - 30);
        g2.drawString(suitIcon, w - 40, h - 10);
    }

    private Color suitColor(Suit suit) {
        return switch (suit) {
            case OROS -> new Color(180, 140, 0);
            case COPAS -> new Color(170, 40, 90);
            case ESPADAS -> new Color(30, 70, 160);
            case BASTOS -> new Color(20, 120, 60);
        };
    }

    private String suitIcon(Suit suit) {
        return switch (suit) {
            case OROS -> "🟡";
            case COPAS -> "🍷";
            case ESPADAS -> "⚔️";
            case BASTOS -> "🌿";
        };
    }
}