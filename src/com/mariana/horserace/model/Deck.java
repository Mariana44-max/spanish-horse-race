package com.mariana.horserace.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<Card> cards = new ArrayList<>();

    public Deck() {
        // Baraja española (40): 1-7 y 10-12 por palo
        for (Suit suit : Suit.values()) {
            for (int rank = 1; rank <= 7; rank++) {
                cards.add(new Card(suit, rank));
            }
            cards.add(new Card(suit, 10));
            cards.add(new Card(suit, 11));
            cards.add(new Card(suit, 12));
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public Card draw() {
        if (cards.isEmpty()) return null;
        return cards.remove(cards.size() - 1);
    }
}