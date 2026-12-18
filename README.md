# FreeCell Solitaire with an AI Solver

My CE301 Individual Capstone Project at the University of Essex: a FreeCell Solitaire game, with an AI that can solve the deal and play its solution on the board. It is written in Java and JavaFX.

## Running it

Requires JDK 25 (tested with temurin-25.0.4.1). Gradle downloads everything else (including JavaFX 27).

| | Windows | Mac and Linux |
|---|---|---|
| Play the game | `.\gradlew run` | `sh gradlew run` |
| Run the tests | `.\gradlew test` | `sh gradlew test` |
| Run the heuristic experiment | `.\gradlew experiment` | `sh gradlew experiment` |

## How to play

Move all 52 cards to the four foundations, building each suit up from ace to king.

- Drag cards from positions to other legal positions (or click the card and then click where you want it to go).
- Columns are built downwards in alternating colours.
- Each free cell can hold one card.
- Several cards in order can be moved together if there is enough free space (a supermove).
- **New Game** creates a fresh game with a different seed, **Undo** takes back a move, and **Solve** lets the AI finish the game from where you are.

## Design

![Class Diagram](Class_Diagram.png)

| Class | What it does |
|---|---|
| `Main` | Starts the program |
| `SolitaireApp` | The window, buttons, timer and playing the AI's solution |
| `BoardView` | Draws the board and handles clicking and dragging |
| `Game` | The current game and its undo history |
| `GameState` | One state of the board, and the rules |
| `Card`, `Deck`, `Move` | The cards, shuffling by seed, and a single move |
| `BestFirstSolver` | The best first search AI |
| `HeuristicExperiment` | Compares heuristic values. Not part of the game |


## How the AI works

The AI uses a best-first search algorithm.

It keeps a queue of states, always explores the one with the lowest score next, and remembers the states it has seen so it never goes round in circles.

It gives up after 50,000 states or when its queue of moves is empty.

The score is a heuristic, which estimates how far a state is from being won:

| Part | Points |
|---|---|
| Each card not on a foundation | 3 |
| Each free cell in use | 2 |
| Each card covering a lower one in its column | 1 |
| Each card out of order in its column | 1 |

## Heuristic Experiment Results

`HeuristicExperiment` solves the same 500 deals with different values, changing one at a time. Moves, states and time are medians for the solved deals. The values are in the same order as the table above.

| Values | Solved | Moves | States checked | Time |
|---|---|---|---|---|
| 3,2,2,1 **(original)** | 476/500 | 104 | 394 | 0.0090 s |
| 2,2,2,1 | 477/500 | 105 | 402 | 0.0093 s |
| 4,2,2,1 | 477/500 | 104 | 367 | 0.0086 s |
| 3,0,2,1 | 472/500 | 116 | 656 | 0.0137 s |
| 3,1,2,1 | 483/500 | 111 | 502 | 0.0123 s |
| 3,3,2,1 | 482/500 | 101 | 248 | 0.0089 s |
| 3,2,0,1 | 446/500 | 105 | 269 | 0.0147 s |
| **3,2,1,1 (used now)** | 480/500 | 100 | 211 | 0.0069 s |
| 3,2,3,1 | 479/500 | 110 | 509 | 0.0107 s |
| 3,2,2,0 | 489/500 | 102 | 388 | 0.0099 s |
| 3,2,2,2 | 483/500 | 105 | 427 | 0.0099 s |

Lowering the covering points from 2 to 1 gave shorter solutions and nearly halved the states checked, so I changed the game to use it. On 500 new deals it also did better than the original values, solving 483 instead of 476.

## Limitations

- Solutions are not guaranteed to be the shortest.
- The AI gives up on about 4% of deals. This does not mean they are impossible - Klaver (2022) cites a test of 100 million random deals where only 1,282 were unsolvable, so only about 0.0013% of deals should be given up.
- Only one value was changed at a time, I'm yet to test for better combinations.

## Tests

There are 21 JUnit tests covering the rules, the game and undo, and the solver ; all the tests pass. The display was tested by playing full games.

## Next Goals

- Test combinations of heuristic values for best first search, and experiment with points for empty columns.
- Compare best-first search with other strategies, such as A* and Depth-first.
- Add a leaderboard comparing search strategies on different hardware with the same seed and more solitaire variations.
- Stretch goal: Implement a reinforcement learning algorithm to compare against search strategies.

## References

- Klaver (2022). *Theoretical and Practical Aspects of Freecell*. Bachelor thesis, LIACS, Leiden University.
- Paul and Helmert (2016). *Optimal Solitaire Game Solutions using A\* Search and Deadlock Analysis*.
- Bjarnason, Tadepalli and Fern (2007). *Searching Solitaire in Real Time*. ICGA Journal.