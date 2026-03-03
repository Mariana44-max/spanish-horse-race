package com.mariana.horserace.model;

public class Card {
    private final Suit suit;
    private final int rank; // 1-7, 10-12

    public Card(Suit suit, int rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getRank() {
        return rank;
    }

    public String getRankName() {
        return switch (rank) {
            case 10 -> "Sota";
            case 11 -> "Caballo";
            case 12 -> "Rey";
            default -> String.valueOf(rank);
        };
    }

    public String getDisplayName() {
        return getRankName() + " de " + suit.getDisplayName();
    }
}