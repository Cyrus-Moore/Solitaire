package dev.cyrusmoore.solitaire;
import java.util.Random;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

// The JavaFX window (public so JavaFX can create it).
public class SolitaireApp extends Application {

    private static final String BUTTON_STYLE = "-fx-background-color: #f0f0f0; -fx-text-fill: #141414; -fx-font-weight: bold; -fx-background-radius: 6;";

    @Override
    public void start(Stage stage) {
        long firstSeed = randomSeed();
        Game game = new Game(firstSeed);
        BoardView board = new BoardView(game);
        board.draw();
        showSeed(stage, firstSeed);

        Button newGame = new Button("New game");
        newGame.setOnAction(_ -> {
            long seed = randomSeed();
            game.newGame(seed);
            board.draw();
            showSeed(stage, seed);
        });

        Button undo = new Button("Undo");
        undo.setOnAction(_ -> {
            game.undo();
            board.draw();
        });

        newGame.setStyle(BUTTON_STYLE);
        undo.setStyle(BUTTON_STYLE);
        newGame.setFocusTraversable(false);
        undo.setFocusTraversable(false);

        // Button toolbar at the top
        BorderPane layout = new BorderPane();

        ToolBar bar = new ToolBar(newGame, undo);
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