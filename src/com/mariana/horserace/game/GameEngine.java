package com.mariana.horserace.game;

import com.mariana.horserace.model.Card;
import com.mariana.horserace.model.Deck;
import com.mariana.horserace.model.Suit;

import java.util.*;

public class GameEngine {

    public static final int TRACK_LENGTH = 7;
    private static final int HIDDEN_CARDS = 7;

    private final List<GameListener> listeners = new ArrayList<>();

    private int playerCount;
    private boolean running;

    private Deck deck;
    private List<Suit> activeSuits;                 // caballos en juego
    private Map<Suit, Integer> horsePositions;      // posición por caballo
    private List<Card> hiddenCards;                 // 7 cartas boca abajo
    private boolean[] revealed;                     // destapadas

    private List<Integer> turnOrder;                // orden aleatorio de jugadores
    private int currentTurnIndex;

    private Map<Integer, Suit> playerSuit;          // jugador -> caballo/palo

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public boolean isRunning() {
        return running;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public List<Suit> getActiveSuits() {
        return Collections.unmodifiableList(activeSuits);
    }

    public Map<Suit, Integer> getHorsePositions() {
        return Collections.unmodifiableMap(horsePositions);
    }

    public List<Card> getHiddenCards() {
        return Collections.unmodifiableList(hiddenCards);
    }

    public boolean isRevealed(int index) {
        return revealed[index];
    }

    public int getCurrentPlayer() {
        return turnOrder.get(currentTurnIndex);
    }

    public Suit getPlayerSuit(int playerIndex) {
        return playerSuit.get(playerIndex);
    }

    public int getDeckSize() {
        return deck == null ? 0 : deck.size();
    }

    public void startNewGame(int playerCount) {
        if (playerCount < 2 || playerCount > 4) {
            throw new IllegalArgumentException("Jugadores debe ser 2 a 4.");
        }

        this.playerCount = playerCount;
        this.running = true;

        deck = new Deck();
        deck.shuffle();

        // Caballos activos: elegir N palos aleatorios
        List<Suit> suitsPool = new ArrayList<>(List.of(Suit.values()));
        Collections.shuffle(suitsPool);
        activeSuits = new ArrayList<>(suitsPool.subList(0, playerCount));

        horsePositions = new EnumMap<>(Suit.class);
        for (Suit suit : activeSuits) {
            horsePositions.put(suit, 0);
        }

        // 7 cartas boca abajo
        hiddenCards = new ArrayList<>();
        for (int i = 0; i < HIDDEN_CARDS; i++) {
            Card c = deck.draw();
            if (c == null) break;
            hiddenCards.add(c);
        }
        revealed = new boolean[HIDDEN_CARDS];

        // Turnos aleatorios
        turnOrder = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) turnOrder.add(i);
        Collections.shuffle(turnOrder);
        currentTurnIndex = 0;

        // Asignar caballo a cada jugador (aleatorio sobre los caballos activos)
        playerSuit = new HashMap<>();
        List<Suit> assign = new ArrayList<>(activeSuits);
        Collections.shuffle(assign);
        for (int i = 0; i < playerCount; i++) {
            playerSuit.put(i, assign.get(i));
        }

        log("✅ Nueva partida: " + playerCount + " jugadores.");
        log("🏇 Caballos en juego: " + suitsToText(activeSuits));
        for (int i = 0; i < playerCount; i++) {
            Suit s = playerSuit.get(i);
            log("Jugador " + (i + 1) + " = " + horseEmoji(s) + " " + s.getDisplayName());
        }
        log("🎲 Orden de turnos: " + turnOrderToText());
        logTurnHeader();
        notifyStateChanged();
    }

    public void drawCardAndPlayTurn() {
        if (!running) return;

        if (deck.isEmpty()) {
            log("⚠️ El mazo se terminó.");
            endGame("Empate (se acabó el mazo).");
            return;
        }

        int currentPlayer = getCurrentPlayer();
        Suit currentHorse = playerSuit.get(currentPlayer);

        log("🎴 Jugador " + (currentPlayer + 1) + " (" + horseEmoji(currentHorse) + " " + currentHorse.getDisplayName() + ") roba carta...");

        Card drawn = deck.draw();
        notifyCardDrawn(drawn);

        // Avanza el caballo del palo que salió (si participa)
        Suit suitToAdvance = drawn.getSuit();
        if (horsePositions.containsKey(suitToAdvance)) {
            int newPos = horsePositions.get(suitToAdvance) + 1;
            horsePositions.put(suitToAdvance, newPos);
            log("➡️ Sale " + drawn.getDisplayName() + " => Avanza " + horseEmoji(suitToAdvance) + " " + suitToAdvance.getDisplayName()
                    + " a posición " + newPos);
        } else {
            log("➡️ Sale " + drawn.getDisplayName() + " => Ese palo NO está en juego (no avanza).");
        }

        // Destapes y retrocesos
        checkRevealAndRetreat();

        // Ganador
        Suit winnerSuit = findWinnerSuit();
        if (winnerSuit != null) {
            Integer winnerPlayer = getPlayerIndexBySuit(winnerSuit); // 0-based
            String winnerMessage;
            if (winnerPlayer != null) {
                winnerMessage = "🏆 Ganó el Jugador " + (winnerPlayer + 1) + " con " + horseEmoji(winnerSuit) + " " + winnerSuit.getDisplayName()
                        + " (llegó a la posición 7).";
            } else {
                winnerMessage = "🏆 Ganó " + horseEmoji(winnerSuit) + " " + winnerSuit.getDisplayName()
                        + " (llegó a la posición 7).";
            }
            endGame(winnerMessage);
            return;
        }

        // Siguiente turno
        currentTurnIndex = (currentTurnIndex + 1) % playerCount;
        logTurnHeader();
        notifyStateChanged();
    }

    private void logTurnHeader() {
        int p = getCurrentPlayer();
        Suit s = playerSuit.get(p);
        log("🎯 Turno: Jugador " + (p + 1) + " (" + horseEmoji(s) + " " + s.getDisplayName() + ")");
    }

    private void checkRevealAndRetreat() {
        for (int i = 0; i < HIDDEN_CARDS; i++) {
            if (revealed[i]) continue;

            int milestone = i + 1; // meta #1 corresponde a posición 1
            boolean allPassed = true;

            for (Suit suit : activeSuits) {
                int pos = horsePositions.getOrDefault(suit, 0);
                if (pos < milestone) {
                    allPassed = false;
                    break;
                }
            }

            if (allPassed) {
                revealed[i] = true;
                Card revealedCard = hiddenCards.get(i);
                log("🂠➡️ Se destapa carta #" + milestone + ": " + revealedCard.getDisplayName());

                Suit retreatSuit = revealedCard.getSuit();
                if (horsePositions.containsKey(retreatSuit)) {
                    int currentPos = horsePositions.get(retreatSuit);
                    int newPos = Math.max(0, currentPos - 1);
                    horsePositions.put(retreatSuit, newPos);
                    log("⬅️ Retrocede " + horseEmoji(retreatSuit) + " " + retreatSuit.getDisplayName() + " a posición " + newPos);
                } else {
                    log("⬅️ El palo " + retreatSuit.getDisplayName() + " no está en juego (nadie retrocede).");
                }
            }
        }
    }

    private Suit findWinnerSuit() {
        for (Suit suit : activeSuits) {
            int pos = horsePositions.getOrDefault(suit, 0);
            if (pos >= TRACK_LENGTH) return suit;
        }
        return null;
    }

    private Integer getPlayerIndexBySuit(Suit suit) {
        for (Map.Entry<Integer, Suit> e : playerSuit.entrySet()) {
            if (e.getValue() == suit) return e.getKey();
        }
        return null;
    }

    private void endGame(String message) {
        running = false;
        log(message);
        for (GameListener l : listeners) {
            l.onGameEnded(message);
        }
        notifyStateChanged();
    }

    private void notifyStateChanged() {
        for (GameListener l : listeners) l.onStateChanged();
    }

    private void notifyCardDrawn(Card card) {
        for (GameListener l : listeners) l.onCardDrawn(card);
    }

    private void log(String message) {
        for (GameListener l : listeners) l.onLog(message);
    }

    private String suitsToText(List<Suit> suits) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < suits.size(); i++) {
            Suit s = suits.get(i);
            sb.append(horseEmoji(s)).append(" ").append(s.getDisplayName());
            if (i < suits.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    private String turnOrderToText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < turnOrder.size(); i++) {
            sb.append("J").append(turnOrder.get(i) + 1);
            if (i < turnOrder.size() - 1) sb.append(" → ");
        }
        return sb.toString();
    }

    private String horseEmoji(Suit suit) {
        return switch (suit) {
            case OROS -> "🟡🐴";
            case COPAS -> "🍷🐴";
            case ESPADAS -> "⚔️🐴";
            case BASTOS -> "🌿🐴";
        };
    }
}