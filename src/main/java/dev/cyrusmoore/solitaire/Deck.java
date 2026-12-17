package dev.cyrusmoore.solitaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

// Holds a deck of cards.
class Deck {

    final ArrayList<Card> cardsInDeck = new ArrayList<>();

    // Populates cardsInDeck with all 52 cards.
    Deck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cardsInDeck.add(new Card(rank, suit));
            }
        }
    }

    // Shuffles the deck. Using a seed, so that a deal can be replayed.
    void shuffle(long seed) {
        Collections.shuffle(cardsInDeck, new Random(seed));

    }
}
