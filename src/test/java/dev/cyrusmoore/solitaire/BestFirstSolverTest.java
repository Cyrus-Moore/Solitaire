package dev.cyrusmoore.solitaire;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BestFirstSolverTest {

    // Helper method: Plays through the list of moves created by the AI. apply() throws an error if any of them is illegal.
    private static GameState playAll(GameState state, List<Move> moves) {
        for (Move move : moves) {
            state = state.apply(move);
        }
        return state;
    }

    @Test
    void solutionReallyWinsTheGame() {
        GameState start = GameState.deal(950024);
        List<Move> moves = new BestFirstSolver().solve(start);
        assertNotNull(moves);
        assertTrue(playAll(start, moves).isWon());
    }

    @Test
    void solvesMostDeals() {
        int solved = 0;
        for (int seed = 0; seed < 20; seed++) {
            if (new BestFirstSolver().solve(GameState.deal(seed)) != null) solved++;
        }
        assertTrue(solved >= 18, "Only solved " + solved + " out of 20");
    }

    @Test
    void wonGameNeedsNoMoves() {
        GameState won = new GameState();
        for (int i = 0; i < 4; i++) won.foundations[i] = 13;
        assertEquals(0, BestFirstSolver.score(won));
        assertTrue(new BestFirstSolver().solve(won).isEmpty());
    }

    @Test
    void givesUpWhenThereIsNoSolution() {
        GameState impossible = new GameState();
        impossible.columns.getFirst().add(new Card(Card.Rank.TWO, Card.Suit.HEARTS));
        assertNull(new BestFirstSolver().solve(impossible));
    }

    @Test
    void solvingDoesNotChangeTheGame() {
        GameState start = GameState.deal(1);
        new BestFirstSolver().solve(start);
        assertEquals(GameState.deal(1).columns, start.columns);
    }

}