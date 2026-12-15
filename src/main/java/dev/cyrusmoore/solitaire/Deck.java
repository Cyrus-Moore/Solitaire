package dev.cyrusmoore.solitaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

// Creates a class which creates and populates cardsInDeck
class Deck {

    // Create a variable that can be accessed to get the cardsInDeck
    final ArrayList<Card> cardsInDeck = new ArrayList<>();

    // Populates cardsInDeck with all 52 cards
    Deck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cardsInDeck.add(new Card(rank, suit));
            }
        }
    }

    // Shuffles the deck. The same seed always gives the same order, so a deal can be replayed
    void shuffle(long seed) {
        Collections.shuffle(cardsInDeck, new Random(seed));

    }
}
