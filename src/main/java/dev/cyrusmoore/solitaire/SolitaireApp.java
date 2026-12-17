package dev.cyrusmoore.solitaire;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

// The JavaFX window (public so JavaFX can create it).
public class SolitaireApp extends Application {

    private static final String BUTTON_STYLE = "-fx-background-color: #f0f0f0; -fx-text-fill: #141414; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String LABEL_STYLE = "-fx-text-fill: #f0f0f0; -fx-font-weight: bold; -fx-padding: 0 0 0 12;";
    private static final String BAR_STYLE = "-fx-background-color: #004d29; -fx-padding: 8 20;";

    // How long the AI waits between moves, so the AI doesn't win instantly.
    private static final int MILLIS_PER_MOVE = 150;

    // How many seconds the current game has been going.
    private int seconds = 0;
    private final Label timeLabel = new Label();

    // JavaFX calls this once the window is ready to be set up.
    @Override
    public void start(Stage stage) {
        long firstSeed = randomSeed();
        Game game = new Game(firstSeed);
        BoardView board = new BoardView(game);
        board.draw();
        showSeed(stage, firstSeed);

        // Shows if the AI found a solution and how many states it checked.
        Label message = new Label();
        message.setStyle(LABEL_STYLE);

        Button newGame = new Button("New game");
        newGame.setOnAction(_ -> {
            long seed = randomSeed();
            game.newGame(seed);
            board.draw();
            showSeed(stage, seed);
            message.setText("");
            seconds = 0;
            showTime();
        });

        Button undo = new Button("Undo");
        undo.setOnAction(_ -> {
            game.undo();
            board.draw();
            message.setText("");
        });

        // Solves from the current state, so it can also finish a game the player started.
        Button solve = new Button("Solve");
        solve.setOnAction(_ -> {
            BestFirstSolver solver = new BestFirstSolver();
            long startTime = System.nanoTime();
            List<Move> moves = solver.solve(game.state);
            double solveSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0;
            if (moves == null) {
                message.setText("No solution found: " + solver.statesChecked + " states checked");
                return;
            }
            message.setText(String.format("Solution found in %.3f seconds: %d states checked", solveSeconds, solver.statesChecked));
            if (moves.isEmpty()) return;

            // Play one move each time the timer ticks.
            Iterator<Move> nextMove = moves.iterator();
            Timeline playback = new Timeline(new KeyFrame(Duration.millis(MILLIS_PER_MOVE), _ -> {
                game.play(nextMove.next());
                board.draw();
            }));
            playback.setCycleCount(moves.size());

            // Ignore the mouse until the AI has finished.
            stage.getScene().getRoot().setMouseTransparent(true);
            playback.setOnFinished(_ -> stage.getScene().getRoot().setMouseTransparent(false));
            playback.play();
        });

        newGame.setStyle(BUTTON_STYLE);
        undo.setStyle(BUTTON_STYLE);
        solve.setStyle(BUTTON_STYLE);
        newGame.setFocusTraversable(false);
        undo.setFocusTraversable(false);
        solve.setFocusTraversable(false);

        BorderPane layout = new BorderPane();

        // Continually updates the timer, until the game is won.
        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), _ -> {
            if (game.state.isWon()) return;
            seconds++;
            showTime();
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        showTime();

        // An empty space that stretches, pushing the move count and time to the right.
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        board.movesLabel.setStyle(LABEL_STYLE);
        timeLabel.setStyle(LABEL_STYLE);

        ToolBar bar = new ToolBar(newGame, undo, solve, message, space, board.movesLabel, timeLabel);

        bar.setStyle(BAR_STYLE);
        layout.setTop(bar);

        layout.setCenter(board);

        stage.setScene(new Scene(layout));
        stage.setResizable(false);
        stage.show();
    }

    // Shows the time as minutes and seconds, rather than just seconds.
    private void showTime() {
        timeLabel.setText(String.format("Time: %d:%02d", seconds / 60, seconds % 60));
    }

    private static long randomSeed() {
        return new Random().nextInt(1_000_000);
    }

    // Shows the seed in the title, so the same game can be played again.
    private static void showSeed(Stage stage, long seed) {
        stage.setTitle("Solitaire Freecell - Seed: " + seed);
    }

}