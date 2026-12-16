package dev.cyrusmoore.solitaire;
import java.util.Random;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

// The JavaFX window (public so JavaFX can create it).
public class SolitaireApp extends Application {

    private final BoardView board = new BoardView();

    @Override
    public void start(Stage stage) {
        // Deal a random game, and show its seed so the same game can be played again
        long seed = new Random().nextInt(1_000_000);
        board.draw(GameState.deal(seed));

        stage.setTitle("Solitaire Freecell - Seed: " + seed);
        stage.setScene(new Scene(board));
        stage.setResizable(false);
        stage.show();
    }

}
