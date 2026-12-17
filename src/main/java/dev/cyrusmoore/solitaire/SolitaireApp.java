package dev.cyrusmoore.solitaire;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

// The JavaFX window (public so JavaFX can create it).
public class SolitaireApp extends Application {

    private static final String BUTTON_STYLE = "-fx-background-color: #f0f0f0; -fx-text-fill: #141414; -fx-font-weight: bold; -fx-background-radius: 6;";

    // How long the AI waits between moves, so they can be followed.
    private static final int MILLIS_PER_MOVE = 150;

    @Override
    public void start(Stage stage) {
        long firstSeed = randomSeed();
        Game game = new Game(firstSeed);
        BoardView board = new BoardView(game);
        board.draw();
        showSeed(stage, firstSeed);

        // Shows what the AI found.
        Label message = new Label();
        message.setStyle("-fx-text-fill: #f0f0f0; -fx-font-weight: bold; -fx-padding: 0 0 0 12;");

        Button newGame = new Button("New game");
        newGame.setOnAction(_ -> {
            long seed = randomSeed();
            game.newGame(seed);
            board.draw();
            showSeed(stage, seed);
            message.setText("");
        });

        Button undo = new Button("Undo");
        undo.setOnAction(_ -> {
            game.undo();
            board.draw();
            message.setText("");
        });

        // Solves from the current position, so it can also finish a game the player started.
        Button solve = new Button("Solve");
        solve.setOnAction(_ -> {
            Solver solver = new Solver();
            List<Move> moves = solver.solve(game.state);
            if (moves == null) {
                message.setText("No solution found (checked " + solver.positionsChecked + " positions)");
                return;
            }
            message.setText("Solved in " + moves.size() + " moves (checked " + solver.positionsChecked + " positions)");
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

        // Button toolbar at the top
        BorderPane layout = new BorderPane();

        ToolBar bar = new ToolBar(newGame, undo, solve, message);
        bar.setStyle("-fx-background-color: #004d29; -fx-padding: 8 20;");
        layout.setTop(bar);

        layout.setCenter(board);

        stage.setScene(new Scene(layout));
        stage.setResizable(false);
        stage.show();
    }

    private static long randomSeed() {
        return new Random().nextInt(1_000_000);
    }

    // Shows the seed in the title, so the same game can be played again.
    private static void showSeed(Stage stage, long seed) {
        stage.setTitle("Solitaire Freecell - Seed: " + seed);
    }

}