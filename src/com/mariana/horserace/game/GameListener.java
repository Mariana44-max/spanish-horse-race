package com.mariana.horserace.game;

import com.mariana.horserace.model.Card;

public interface GameListener {
    void onStateChanged();
    void onLog(String message);
    void onCardDrawn(Card card);
    void onGameEnded(String winnerText);
}