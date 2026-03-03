package com.mariana.horserace.ui;

import com.mariana.horserace.game.GameEngine;
import com.mariana.horserace.model.Card;
import com.mariana.horserace.model.Suit;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class BoardPanel extends JPanel {

    private final CardView[] trackCards = new CardView[GameEngine.TRACK_LENGTH];
    private final JPanel horsesGrid = new JPanel();

    private JLabel statusLabel;

    public BoardPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Theme.BG);

        add(createTrackPanel(), BorderLayout.NORTH);

        horsesGrid.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                "🏁 Carrera de Caballos (posición 0 → 7)"
        ));
        horsesGrid.setBackground(Theme.PANEL);
        add(horsesGrid, BorderLayout.CENTER);

        statusLabel = new JLabel("Estado: esperando partida...");
        statusLabel.setFont(Theme.FONT_BOLD);
        statusLabel.setForeground(Theme.TEXT);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(Theme.PANEL_2);
        statusLabel.setBorder(new EmptyBorder(8, 10, 8, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel createTrackPanel() {
        JPanel panel = new JPanel(new GridLayout(1, GameEngine.TRACK_LENGTH, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                "🂠 7 Cartas boca abajo (metas)"
        ));
        panel.setBackground(Theme.PANEL);

        for (int i = 0; i < GameEngine.TRACK_LENGTH; i++) {
            CardView cv = new CardView();
            cv.setFaceDown(true);
            trackCards[i] = cv;

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setOpaque(false);

            JLabel meta = new JLabel("Meta #" + (i + 1), SwingConstants.CENTER);
            meta.setForeground(Theme.TEXT_DIM);
            meta.setFont(Theme.FONT_UI);

            wrapper.add(cv, BorderLayout.CENTER);
            wrapper.add(meta, BorderLayout.SOUTH);

            panel.add(wrapper);
        }
        return panel;
    }

    public void render(GameEngine engine, String lastCardText) {
        if (engine == null || !engine.isRunning()) {
            statusLabel.setText("Estado: partida no iniciada.");
            renderTrackEmpty();

            horsesGrid.removeAll();
            horsesGrid.setLayout(new GridLayout(1, 1));
            JLabel msg = new JLabel("Inicia una partida para ver la carrera.", SwingConstants.CENTER);
            msg.setForeground(Theme.TEXT);
            msg.setFont(Theme.FONT_BOLD);
            horsesGrid.add(msg);

            revalidate();
            repaint();
            return;
        }

        renderTrack(engine.getHiddenCards(), engine);

        List<Suit> suits = engine.getActiveSuits();
        Map<Suit, Integer> positions = engine.getHorsePositions();

        horsesGrid.removeAll();
        horsesGrid.setLayout(new GridLayout(suits.size(), 1, 0, 10));
        horsesGrid.setBackground(Theme.PANEL);

        for (Suit suit : suits) {
            int pos = positions.getOrDefault(suit, 0);
            horsesGrid.add(createHorseRow(suit, pos));
        }

        int currentPlayer = engine.getCurrentPlayer();
        Suit currentSuit = engine.getPlayerSuit(currentPlayer);

        statusLabel.setText(
                "Turno: Jugador " + (currentPlayer + 1)
                        + " (" + horseEmoji(currentSuit) + " " + currentSuit.getDisplayName() + ")"
                        + " | Mazo: " + engine.getDeckSize()
        );

        revalidate();
        repaint();
    }

    private JPanel createHorseRow(Suit suit, int horsePos) {
        JPanel row = new JPanel(new GridLayout(1, GameEngine.TRACK_LENGTH + 1, 8, 8));
        row.setBackground(Theme.PANEL);

        row.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                horseEmoji(suit) + " Caballo: " + suit.getDisplayName()
        ));

        Color base = suitBaseColor(suit);

        row.add(cellLabel(horsePos == 0 ? "🐴" : "0", horsePos == 0, base));
        for (int i = 1; i <= GameEngine.TRACK_LENGTH; i++) {
            boolean here = (horsePos == i);
            row.add(cellLabel(here ? "🐴" : String.valueOf(i), here, base));
        }

        return row;
    }

    private JLabel cellLabel(String text, boolean highlight, Color baseColor) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBorder(new LineBorder(new Color(110, 110, 110)));

        if (highlight) {
            lbl.setBackground(new Color(200, 255, 200));
            lbl.setForeground(Color.BLACK);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
        } else {
            lbl.setBackground(baseColor);
            lbl.setForeground(new Color(25, 25, 25));
            lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        }
        return lbl;
    }

    private void renderTrack(List<Card> hidden, GameEngine engine) {
        for (int i = 0; i < GameEngine.TRACK_LENGTH; i++) {
            if (i >= hidden.size()) {
                trackCards[i].setFaceDown(true);
                trackCards[i].setCard(null);
                continue;
            }

            Card c = hidden.get(i);

            if (engine.isRevealed(i)) {
                // carta revelada
                trackCards[i].setFaceDown(false);
                trackCards[i].setCard(c);

                // brillo 1 segundo al destapar
                if (!trackCards[i].isShowing()) continue;
                flashHighlight(trackCards[i]);

            } else {
                // carta boca abajo
                trackCards[i].setFaceDown(true);
                trackCards[i].setCard(null);
                trackCards[i].setHighlight(false);
            }
        }
    }

    private void flashHighlight(CardView cv) {
        cv.setHighlight(true);
        Timer t = new Timer(900, e -> cv.setHighlight(false));
        t.setRepeats(false);
        t.start();
    }

    private void renderTrackEmpty() {
        for (int i = 0; i < GameEngine.TRACK_LENGTH; i++) {
            trackCards[i].setFaceDown(true);
            trackCards[i].setCard(null);
            trackCards[i].setHighlight(false);
        }
    }

    private String horseEmoji(Suit suit) {
        return switch (suit) {
            case OROS -> "🟡🐴";
            case COPAS -> "🍷🐴";
            case ESPADAS -> "⚔️🐴";
            case BASTOS -> "🌿🐴";
        };
    }

    private Color suitBaseColor(Suit suit) {
        // Colores suaves por palo (visibles y elegantes)
        return switch (suit) {
            case OROS -> new Color(255, 250, 210);
            case COPAS -> new Color(255, 235, 240);
            case ESPADAS -> new Color(235, 245, 255);
            case BASTOS -> new Color(235, 255, 235);
        };
    }
}