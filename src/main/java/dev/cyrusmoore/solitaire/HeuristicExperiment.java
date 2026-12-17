package dev.cyrusmoore.solitaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Compares heuristic values by solving the same deals with each one. Not part of the game.
class HeuristicExperiment {

    static final int DEALS = 500;

    static void main() {

        System.out.printf("%n%-11s%-11s%-10s%-11s%s%n", "Values", "Solved", "Moves", "States", "Time");

        // Warm-up - as first test takes longer than it should.
        test(3, 2, 2, 1);

        // My baseline.
        test(3, 2, 2, 1);

        // Changing values for cards not on a foundation.
        //test(0, 2, 2, 1); Would result in AI not getting rewarded for putting a card on a foundation.
        test(2, 2, 2, 1);
        test(4, 2, 2, 1);

        // Changing values for cards in free cells.
        test(3, 0, 2, 1);
        test(3, 1, 2, 1);
        test(3, 3, 2, 1);

        // Changing values for cards covering lower cards.
        test(3, 2, 0, 1);
        test(3, 2, 1, 1);
        test(3, 2, 3, 1);

        // Changing values for cards out of order.
        test(3, 2, 2, 0);
        test(3, 2, 2, 2);
    }

    static void test(int notOnFoundation, int freeCell, int covering, int outOfOrder) {
        BestFirstSolver.notOnFoundationPoints = notOnFoundation;
        BestFirstSolver.freeCellPoints = freeCell;
        BestFirstSolver.coveringPoints = covering;
        BestFirstSolver.outOfOrderPoints = outOfOrder;

        List<Integer> moves = new ArrayList<>();
        List<Integer> states = new ArrayList<>();
        List<Double> times = new ArrayList<>();

        for (int seed = 0; seed < DEALS; seed++) {
            GameState start = GameState.deal(seed);
            BestFirstSolver solver = new BestFirstSolver();
            long startTime = System.nanoTime();
            List<Move> solution = solver.solve(start);
            double milliseconds = (System.nanoTime() - startTime) / 1_000_000.0;
            if (solution == null) continue;
            moves.add(solution.size());
            states.add(solver.statesChecked);
            times.add(milliseconds);
        }

        // Print the median values (only for solved deals).
        Collections.sort(moves);
        Collections.sort(states);
        Collections.sort(times);
        int middle = moves.size() / 2;
        System.out.printf("%d,%d,%d,%d    %d/%d    %-10d%-11d%.4f s%n",
                notOnFoundation, freeCell, covering, outOfOrder, moves.size(), DEALS,
                moves.get(middle), states.get(middle), times.get(middle) / 1000);
    }

}