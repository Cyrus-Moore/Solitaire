package dev.cyrusmoore.solitaire;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GameTest {

    @Test
    void twoClicksMoveACard() {
        Game game = new Game(1);
        Card top = game.state.columns.getFirst().getLast();
        game.click(Move.Place.COLUMN, 0, 1);
        assertTrue(game.isSelected(Move.Place.COLUMN, 0, 1));
        game.click(Move.Place.FREE_CELL, 2, 1);
        assertEquals(top, game.state.freeCells[2]);
        assertFalse(game.isSelected(Move.Place.COLUMN, 0, 1));
    }

    @Test
    void illegalMoveChangesNothing() {
        Game game = new Game(1);
        GameState before = game.state;
        game.click(Move.Place.COLUMN, 0, 1);
        game.click(Move.Place.COLUMN, 0, 1); // onto itself
        assertSame(game.state, before);
    }

    @Test
    void emptyPlacesCannotBeSelected() {
        Game game = new Game(1);
        game.click(Move.Place.FREE_CELL, 0, 1);
        game.click(Move.Place.FOUNDATION, 0, 1);
        assertFalse(game.isSelected(Move.Place.FREE_CELL, 0, 1));
        assertFalse(game.isSelected(Move.Place.FOUNDATION, 0, 1));
    }

    @Test
    void undoGoesBackOneMove() {
        Game game = new Game(1);
        GameState start = game.state;
        game.click(Move.Place.COLUMN, 0, 1);
        game.click(Move.Place.FREE_CELL, 0, 1);
        game.undo();
        assertSame(game.state, start);
        game.undo(); // nothing left to undo, so nothing happens
        assertSame(game.state, start);
    }

    @Test
    void draggingMovesACard() {
        Game game = new Game(1);
        Card top = game.state.columns.get(0).getLast();
        game.click(Move.Place.COLUMN, 5, 1); // an earlier selection should be ignored
        game.drag(Move.Place.COLUMN, 0, 1, Move.Place.FREE_CELL, 3);
        assertEquals(top, game.state.freeCells[3]);
    }

}