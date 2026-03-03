package com.mariana.horserace.ui;

import com.mariana.horserace.game.GameEngine;
import com.mariana.horserace.game.GameListener;
import com.mariana.horserace.model.Card;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame implements GameListener {

    private final GameEngine engine = new GameEngine();

    private final BoardPanel boardPanel = new BoardPanel();

    private final JComboBox<Integer> playersCombo = new JComboBox<>(new Integer[]{2, 3, 4});
    private final JButton startButton = new JButton("Iniciar partida");
    private final JButton drawButton = new JButton("Robar carta (turno)");
    private final JButton resetButton = new JButton("Reiniciar");
    private final JButton rulesButton = new JButton("Ver reglas");

    private final JTextArea logArea = new JTextArea(12, 40);

    // Carta grande (última carta)
    private final CardView lastCardView = new CardView();

    private String lastCardText = null;

    public MainFrame() {
        super("Carrera de Caballos - Baraja Española (Mariana)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        engine.addListener(this);

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(createRightPanel(), BorderLayout.EAST);

        drawButton.setEnabled(false);
        resetButton.setEnabled(false);

        boardPanel.render(null, null);

        SwingUtilities.invokeLater(this::showRulesDialog);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(Theme.BG);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(Theme.BG);

        JLabel playersLbl = new JLabel("Jugadores (2-4):");
        playersLbl.setForeground(Theme.TEXT);
        playersLbl.setFont(Theme.FONT_BOLD);

        left.add(playersLbl);
        left.add(playersCombo);
        left.add(startButton);
        left.add(drawButton);
        left.add(resetButton);
        left.add(rulesButton);

        panel.add(left, BorderLayout.WEST);

        // Panel de “última carta” (carta grande)
        JPanel lastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        lastPanel.setBackground(Theme.BG);

        JLabel lastLbl = new JLabel("Última carta:");
        lastLbl.setForeground(Theme.TEXT);
        lastLbl.setFont(Theme.FONT_BOLD);

        lastCardView.setPreferredSize(new Dimension(100, 140));
        lastCardView.setFaceDown(true);
        lastCardView.setCard(null);

        lastPanel.add(lastLbl);
        lastPanel.add(lastCardView);

        panel.add(lastPanel, BorderLayout.EAST);

        startButton.addActionListener(e -> onStart());
        drawButton.addActionListener(e -> onDraw());
        resetButton.addActionListener(e -> onReset());
        rulesButton.addActionListener(e -> showRulesDialog());

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(430, 0));
        panel.setBackground(Theme.BG);

        // ESTADO
        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        statusPanel.setBackground(Theme.PANEL);
        statusPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                "Estado del juego"
        ));

        JLabel win = new JLabel("🏆 Condición de victoria: llegar a la posición 7.");
        win.setForeground(Theme.TEXT);
        win.setFont(Theme.FONT_BOLD);

        JLabel lose = new JLabel("❌ Pierde: todo caballo que no llegue primero a 7.");
        lose.setForeground(Theme.TEXT_DIM);
        lose.setFont(Theme.FONT_UI);

        statusPanel.add(win);
        statusPanel.add(lose);

        panel.add(statusPanel, BorderLayout.NORTH);

        // BITÁCORA
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        logArea.setBackground(new Color(18, 18, 18));
        logArea.setForeground(new Color(235, 235, 235));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                "Bitácora / Registro"
        ));

        panel.add(scroll, BorderLayout.CENTER);

        // AYUDA
        JLabel help = new JLabel("""
                <html>
                <b>Ayuda rápida</b><br>
                • Robas carta → avanza el caballo del palo.<br>
                • Cuando TODOS pasan meta #k → se destapa carta #k.<br>
                • El palo destapado retrocede 1.<br>
                • Gana el primero en llegar a 7.
                </html>
                """);
        help.setOpaque(true);
        help.setBackground(Theme.PANEL);
        help.setForeground(Theme.TEXT);
        help.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                "Tip para el video"
        ));
        help.setFont(Theme.FONT_UI);

        panel.add(help, BorderLayout.SOUTH);

        return panel;
    }

    private void onStart() {
        int players = (Integer) playersCombo.getSelectedItem();

        logArea.setText("");
        lastCardText = null;
        lastCardView.setFaceDown(true);
        lastCardView.setCard(null);
        lastCardView.setHighlight(false);

        engine.startNewGame(players);

        startButton.setEnabled(false);
        playersCombo.setEnabled(false);
        drawButton.setEnabled(true);
        resetButton.setEnabled(true);

        showRulesDialog();
    }

    private void onDraw() {
        engine.drawCardAndPlayTurn();
    }

    private void onReset() {
        startButton.setEnabled(true);
        playersCombo.setEnabled(true);
        drawButton.setEnabled(false);
        resetButton.setEnabled(false);

        lastCardText = null;
        lastCardView.setFaceDown(true);
        lastCardView.setCard(null);
        lastCardView.setHighlight(false);

        logArea.append("🔄 Reiniciado. Elige jugadores e inicia nueva partida.\n");

        boardPanel.render(null, null);
    }

    // -------- Reglas PRO (ventana bonita con scroll) --------

    private void showRulesDialog() {
        JDialog dialog = new JDialog(this, "Reglas del juego", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JEditorPane editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setEditable(false);
        editor.setText(buildRulesHtmlPro());
        editor.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(editor);
        scrollPane.setPreferredSize(new Dimension(700, 560));

        JButton okButton = new JButton("Entendido");
        okButton.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(okButton);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String buildRulesHtmlPro() {
        return ("""
<html>
<head>
  <style>
    body { font-family: Arial; font-size: 13px; background:#f6f7f9; }
    .card { background: #ffffff; border: 1px solid #dcdcdc; padding: 14px; border-radius: 12px; }
    h2 { margin-top: 0; }
    .tag { display:inline-block; padding: 4px 8px; border-radius: 10px; background:#f1f1f1; margin-right:6px; margin-bottom:6px; }
    .ok { color: #1a7f37; font-weight: bold; }
    .bad { color: #b42318; font-weight: bold; }
    li { margin-bottom: 6px; }
    .section { margin-top: 12px; }
    .example { background:#f8fafc; border:1px solid #e5e7eb; padding:10px; border-radius:10px; }
  </style>
</head>
<body>
  <div class="card">
    <h2>🏇 Carrera de Caballos (Baraja Española)</h2>

    <div class="section">
      <span class="tag">👥 2–4 jugadores</span>
      <span class="tag">🂠 7 metas</span>
      <span class="tag">➡️ Avance por palo</span>
      <span class="tag">⬅️ Retroceso por destape</span>
    </div>

    <div class="section">
      <b>Objetivo:</b> El primer caballo que llegue a la <b>posición 7</b> gana.
    </div>

    <div class="section">
      <b>Preparación</b>
      <ul>
        <li>Se juega con <b>2 a 4 jugadores</b>.</li>
        <li>Participan tantos caballos (palos) como jugadores:
          <b>Oros 🟡</b>, <b>Copas 🍷</b>, <b>Espadas ⚔️</b>, <b>Bastos 🌿</b>.
        </li>
        <li>Se colocan <b>7 cartas boca abajo</b> como pista (metas #1 a #7).</li>
      </ul>
    </div>

    <div class="section">
      <b>Cómo se juega</b>
      <ol>
        <li>En cada turno se roba una carta del mazo.</li>
        <li>El <b>palo</b> de la carta hace que avance el caballo de ese palo <b>+1</b> (si está participando).</li>
        <li>Cuando <b>todos los caballos</b> hayan pasado la meta #k (posición ≥ k), se <b>destapa</b> la carta #k.</li>
        <li>El palo destapado hace que ese caballo <b>retroceda 1</b> (mínimo 0).</li>
      </ol>
    </div>

    <div class="section example">
      <b>Ejemplo rápido:</b><br>
      • Sale una carta de <b>Copas 🍷</b> → avanza Copas.<br>
      • Todos pasan meta #1 → se destapa carta #1.<br>
      • Si sale <b>Espadas ⚔️</b> en el destape → Espadas retrocede 1.
    </div>

    <div class="section">
      <b>¿Cuándo se gana?</b><br>
      <span class="ok">✅ Gana</span> el primero que llegue a la <b>posición 7</b>.
    </div>

    <div class="section">
      <b>¿Cuándo se pierde?</b><br>
      <span class="bad">❌ Pierden</span> todos los demás.
    </div>
  </div>
</body>
</html>
""").stripLeading();
    }

    // -------- GameListener --------

    @Override
    public void onStateChanged() {
        boardPanel.render(engine, lastCardText);
    }

    @Override
    public void onLog(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    @Override
    public void onCardDrawn(Card card) {
        if (card == null) return;

        lastCardText = card.getDisplayName();

        // Mostrar carta grande
        lastCardView.setFaceDown(false);
        lastCardView.setCard(card);
        lastCardView.setHighlight(true);

        Timer t = new Timer(700, e -> lastCardView.setHighlight(false));
        t.setRepeats(false);
        t.start();
    }

    @Override
    public void onGameEnded(String winnerText) {
        drawButton.setEnabled(false);

        JOptionPane.showMessageDialog(
                this,
                "<html><h2>🏁 Fin del juego</h2><p>" + winnerText + "</p></html>",
                "Resultado",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}