package dev.cyrusmoore.solitaire;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

// The AI. It finds a list of moves that wins the game, using best-first search.
// It starts the next round of searching from the position with the lowest score.
class Solver {

    // Give up after this many positions.
    static final int MAX_POSITIONS = 50_000;

    // How many positions the last search looked at.
    int positionsChecked;

    // One position in the search, and the move that led to it from the previous one.
    private record Step(GameState state, Move move, Step previous, int score) { }

    // Returns the winning moves in order, or null if no solution was found.
    List<Move> solve(GameState start) {
        positionsChecked = 0;

        // Positions waiting to be explored. The lowest score always comes out first.
        PriorityQueue<Step> waiting = new PriorityQueue<>(Comparator.comparingInt(Step::score));
        // Positions already found, so the search never goes round in circles.
        Set<Object> seen = new HashSet<>();

        waiting.add(new Step(start, null, null, score(start)));
        seen.add(key(start));

        while (!waiting.isEmpty() && positionsChecked < MAX_POSITIONS) {
            Step step = waiting.poll();
            positionsChecked++;
            if (step.state().isWon()) return movesTo(step);

            // Try every legal move from here, and keep any position that is new.
            for (Move move : step.state().legalMoves()) {
                GameState next = step.state().apply(move);
                if (seen.add(key(next))) {
                    waiting.add(new Step(next, move, step, score(next)));
                }
            }
        }
        return null;
    }

    // The heuristic: estimates how far a position is from being won. Lower is better, 0 is a win.
    static int score(GameState state) {
        int score = 0;

        // Every card still to reach a foundation.
        for (int top : state.foundations) {
            score += 3 * (Card.Rank.KING.value - top);
        }

        // Every free cell in use, because that space is needed for moving cards.
        for (Card card : state.freeCells) {
            if (card != null) score += 2;
        }

        for (List<Card> column : state.columns) {
            int lowestAbove = Card.Rank.KING.value;
            for (int i = 1; i < column.size(); i++) {
                Card card = column.get(i);
                Card above = column.get(i - 1);
                lowestAbove = Math.min(lowestAbove, above.rank().value);

                // Cards that are out of order will have to be moved apart.
                if (!GameState.canStack(card, above)) score += 1;
                // A card covering a lower one is in the way, as low cards are needed first.
                if (card.rank().value > lowestAbove) score += 2;
            }
        }
        return score;
    }

    // Two positions count as the same if only the order of the columns or free cells is different.
    private static Object key(GameState state) {
        return List.of(new HashSet<>(state.columns), new HashSet<>(Arrays.asList(state.freeCells)));
    }

    // Follows the steps back from the win to the start, to get the moves in order.
    private static List<Move> movesTo(Step last) {
        LinkedList<Move> moves = new LinkedList<>();
        for (Step step = last; step.previous() != null; step = step.previous()) {
            moves.addFirst(step.move());
        }
        return moves;
    }

}