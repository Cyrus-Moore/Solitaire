package dev.cyrusmoore.solitaire;

import java.util.*;

// The best-first search AI. It finds a list of moves that wins the game.
// It starts the next round of searching from the state with the lowest score according to the heuristic.
class BestFirstSolver {

    // Give up after this many states.
    static final int MAX_STATES = 50_000;

    // Default values representing points for each part of the heuristic.
    static int notOnFoundationPoints = 3;
    static int freeCellPoints = 2;
    static int coveringPoints = 1;
    static int outOfOrderPoints = 1;

    int statesChecked;

    // One state in the search, and the move that led to it from the previous one.
    private record Step(GameState state, Move move, Step previous, int score) {
    }

    // Returns the winning moves in order, or null if no solution was found.
    List<Move> solve(GameState start) {
        statesChecked = 0;

        // States waiting to be explored. The lowest score always comes out first.
        PriorityQueue<Step> waiting = new PriorityQueue<>(Comparator.comparingInt(Step::score));
        // States already found, so the search never goes round in circles.
        Set<Object> seen = new HashSet<>();

        waiting.add(new Step(start, null, null, score(start)));
        seen.add(key(start));

        while (!waiting.isEmpty() && statesChecked < MAX_STATES) {
            Step step = waiting.poll();
            statesChecked++;
            if (step.state().isWon()) return movesTo(step);

            // Try every legal move from here, and keep any state that is new.
            for (Move move : step.state().legalMoves()) {
                GameState next = step.state().apply(move);
                if (seen.add(key(next))) {
                    waiting.add(new Step(next, move, step, score(next)));
                }
            }
        }
        return null;
    }

    // The heuristic: estimates how far a state is from being won. Lower is better, 0 is a win.
    static int score(GameState state) {
        int score = 0;

        // Every card still to reach a foundation.
        for (int top : state.foundations) {
            score += notOnFoundationPoints * (Card.Rank.KING.value - top);
        }

        // Every free cell in use, because that space is needed for moving cards.
        for (Card card : state.freeCells) {
            if (card != null) score += freeCellPoints;
        }

        for (List<Card> column : state.columns) {
            int lowestAbove = Card.Rank.KING.value;
            for (int i = 1; i < column.size(); i++) {
                Card card = column.get(i);
                Card above = column.get(i - 1);
                lowestAbove = Math.min(lowestAbove, above.rank().value);

                // Cards that are out of order will have to be moved apart.
                if (!GameState.canStack(card, above)) score += outOfOrderPoints;
                // A card covering a lower one is in the way, as low cards are needed first.
                if (card.rank().value > lowestAbove) score += coveringPoints;
            }
        }
        return score;
    }

    // Two states count as the same if only the order of the columns or free cells is different.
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