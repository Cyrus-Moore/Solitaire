package dev.cyrusmoore.solitaire;

import java.util.ArrayList;
import java.util.List;

// One game being played: the current state, the history of states, and which cards the player has selected.
class Game {

    GameState state;
    private final List<GameState> history = new ArrayList<>();
    private Move.Place selectedPlace;
    private int selectedIndex;
    private int selectedCount;

    Game(long seed) {
        newGame(seed);
    }

    // Starts again with a new deal.
    void newGame(long seed) {
        state = GameState.deal(seed);
        history.clear();
        selectedPlace = null;
    }

    // The first click selects cards, the second click tries to move them.
    void click(Move.Place place, int index, int count) {
        if (selectedPlace == null) {
            select(place, index, count);
        } else {
            moveSelectedTo(place, index);
        }
    }

    // Dragging does the same as two clicks: pick the cards up, then put them down.
    void drag(Move.Place from, int fromIndex, int count, Move.Place to, int toIndex) {
        selectedPlace = null;
        click(from, fromIndex, count);
        click(to, toIndex, 1);
    }

    // Checks there are cards here, and that they are in order if there is more than one.
    boolean canPickUp(Move.Place place, int index, int count) {
        Move pickUp = new Move(place, index, place, index, count);
        return !state.cardsToMove(pickUp).isEmpty();
    }

    // Selects cards if they can actually be picked up.
    private void select(Move.Place place, int index, int count) {
        Move pickUp = new Move(place, index, place, index, count);
        if (state.cardsToMove(pickUp).isEmpty()) return;
        selectedPlace = place;
        selectedIndex = index;
        selectedCount = count;
    }

    // Moves the selected cards if the rules allow it. Then clears selection.
    private void moveSelectedTo(Move.Place place, int index) {
        Move move = new Move(selectedPlace, selectedIndex, place, index, selectedCount);
        play(move);
    }

    // Makes one move if the rules allow it. The player and the AI both use this.
    void play(Move move) {
        selectedPlace = null;
        if (state.isLegal(move)) {
            history.add(state);
            state = state.apply(move);
        }
    }

    // Counts how many moves have been made. Undoing moves reduces count.
    int movesMade() {
        return history.size();
    }

    // Goes back to the position before the last move.
    void undo() {
        if (history.isEmpty()) return;
        state = history.removeLast();
        selectedPlace = null;
    }

    // Checks whether a card is one of the selected ones. Count is how many cards will be picked up.
    boolean isSelected(Move.Place place, int index, int count) {
        return selectedPlace == place && selectedIndex == index && count <= selectedCount;
    }

}