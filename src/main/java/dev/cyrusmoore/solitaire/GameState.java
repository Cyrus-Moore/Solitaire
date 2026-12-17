package dev.cyrusmoore.solitaire;

import java.util.ArrayList;
import java.util.List;

// One possible state of the game, and the rules for moving to the next state.
class GameState {

    static final int COLUMNS = 8;
    static final int FREE_CELLS = 4;

    final List<List<Card>> columns = new ArrayList<>();
    final Card[] freeCells = new Card[FREE_CELLS];
    final int[] foundations = new int[Card.Suit.values().length];

    // Creates an empty board (8 columns no cards).
    GameState() {
        for (int i = 0; i < COLUMNS; i++) {
            columns.add(new ArrayList<>());
        }
    }

    // Shuffles a deck and deals it ; four columns get 7 cards and four get 6. (Rules from Klaver, 2022)
    static GameState deal(long seed) {
        Deck deck = new Deck();
        deck.shuffle(seed);
        GameState state = new GameState();
        for (int i = 0; i < deck.cardsInDeck.size(); i++) {
            state.columns.get(i % COLUMNS).add(deck.cardsInDeck.get(i));
        }
        return state;
    }

    // Makes a copy of the boards state, so move attempts won't overwrite the current states.
    GameState copy() {
        GameState copy = new GameState();
        for (int i = 0; i < COLUMNS; i++) {
            copy.columns.get(i).addAll(columns.get(i));
        }
        System.arraycopy(freeCells, 0, copy.freeCells, 0, FREE_CELLS);
        System.arraycopy(foundations, 0, copy.foundations, 0, foundations.length);
        return copy;
    }

    // The game is won when every suit's foundation has the king.
    boolean isWon() {
        for (int top : foundations) {
            if (top != Card.Rank.KING.value) return false;
        }
        return true;
    }

    // Used to check a card can actually go where its moving. (Rules from Klaver, 2022)
    static boolean canStack(Card moving, Card target) {
        return moving.suit().colour != target.suit().colour
                && moving.rank().value + 1 == target.rank().value;
    }

    // Checks a card moving to a foundation is actually in order.
    boolean canGoToFoundation(Card card) {
        return foundations[card.suit().ordinal()] + 1 == card.rank().value;
    }

    // How many cards can move together - calculated based on if the moves could be made 1 by 1.
    // Called a "Supermove" by Klaver, 2022: maxCardsInOneMove = (empty free cells + 1) * 2 ^ (empty columns).
    int maxCardsInOneMove(boolean movingToEmptyColumn) {
        int emptyCells = 0;
        for (Card card : freeCells) {
            if (card == null) emptyCells++;
        }
        int emptyColumns = 0;
        for (List<Card> column : columns) {
            if (column.isEmpty()) emptyColumns++;
        }
        if (movingToEmptyColumn) emptyColumns--;
        return (emptyCells + 1) * (1 << emptyColumns);
    }

    // Checks whether a move follows the rules I defined.
    boolean isLegal(Move move) {
        List<Card> cards = cardsToMove(move);

        if (cards.isEmpty()) return false;
        Card first = cards.getFirst();

        if (move.to() == Move.Place.FOUNDATION) {
            if (cards.size() != 1) return false;
            if (move.toIndex() != first.suit().ordinal()) return false;
            return canGoToFoundation(first);
        }

        if (move.to() == Move.Place.FREE_CELL) {
            if (cards.size() != 1) return false;
            if (move.from() != Move.Place.COLUMN) return false;
            return freeCells[move.toIndex()] == null;
        }

        if (move.from() == Move.Place.COLUMN && move.fromIndex() == move.toIndex()) return false;
        List<Card> target = columns.get(move.toIndex());
        if (cards.size() > maxCardsInOneMove(target.isEmpty())) return false;
        if (target.isEmpty()) return true;
        return canStack(first, target.getLast());
    }

    // Finds the cards a move would pick up. Returns an empty list if they cannot be picked up.
    List<Card> cardsToMove(Move move) {
        if (move.from() == Move.Place.FREE_CELL) {
            Card card = freeCells[move.fromIndex()];
            return card == null || move.count() != 1 ? List.of() : List.of(card);
        }

        // Cards can't come back off a foundation because this would add many more moves. (Called "Worrying Back" by Klaver, 2022)
        if (move.from() != Move.Place.COLUMN) return List.of();

        List<Card> column = columns.get(move.fromIndex());
        if (move.count() < 1 || move.count() > column.size()) return List.of();
        List<Card> cards = column.subList(column.size() - move.count(), column.size());

        // Checks that the cards trying to be moved are in order
        for (int i = 1; i < cards.size(); i++) {
            if (!canStack(cards.get(i), cards.get(i - 1))) return List.of();
        }
        return List.copyOf(cards);
    }

    // Returns the state after a move.
    GameState apply(Move move) {
        if (!isLegal(move)) throw new IllegalArgumentException("Illegal move: " + move);
        List<Card> cards = cardsToMove(move);
        GameState next = copy();

        // Pick the cards up
        if (move.from() == Move.Place.FREE_CELL) {
            next.freeCells[move.fromIndex()] = null;
        } else {
            List<Card> column = next.columns.get(move.fromIndex());
            column.subList(column.size() - move.count(), column.size()).clear();
        }

        // Put them down
        if (move.to() == Move.Place.FOUNDATION) {
            next.foundations[move.toIndex()]++;
        } else if (move.to() == Move.Place.FREE_CELL) {
            next.freeCells[move.toIndex()] = cards.getFirst();
        } else {
            next.columns.get(move.toIndex()).addAll(cards);
        }
        return next;
    }

    // Lists every legal move by trying them all.
    List<Move> legalMoves() {
        List<Move> moves = new ArrayList<>();
        for (int i = 0; i < COLUMNS; i++) {
            for (int count = 1; count <= columns.get(i).size(); count++) {
                addLegalMoves(moves, Move.Place.COLUMN, i, count);
            }
        }
        for (int i = 0; i < FREE_CELLS; i++) {
            addLegalMoves(moves, Move.Place.FREE_CELL, i, 1);
        }
        return moves;
    }

    // Tries one pick-up against every possible destination
    private void addLegalMoves(List<Move> moves, Move.Place from, int fromIndex, int count) {
        for (Move.Place to : Move.Place.values()) {
            int places = to == Move.Place.COLUMN ? COLUMNS : 4;
            for (int toIndex = 0; toIndex < places; toIndex++) {
                Move move = new Move(from, fromIndex, to, toIndex, count);
                if (isLegal(move)) moves.add(move);
            }
        }
    }

}
