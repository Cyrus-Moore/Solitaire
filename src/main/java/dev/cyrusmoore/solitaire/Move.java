package dev.cyrusmoore.solitaire;

// Records one move: take "count" cards from one place and put them in another
record Move(Place from, int fromIndex, Place to, int toIndex, int count) {

    // The three kinds of place a card can be
    enum Place {
        COLUMN,
        FREE_CELL,
        FOUNDATION
    }

}
