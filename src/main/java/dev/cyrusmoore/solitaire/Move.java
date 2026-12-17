package dev.cyrusmoore.solitaire;

// Creates a record class for one move: describes how many cards are moving, where they're coming from, and where they're going.
record Move(Place from, int fromIndex, Place to, int toIndex, int count) {

    // The three types of positions a card can be in.
    enum Place {
        COLUMN,
        FREE_CELL,
        FOUNDATION
    }

}
