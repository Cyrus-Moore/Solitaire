package dev.cyrusmoore.solitaire;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

// Draws the game on screen and passes clicks and drags on to Game. All the rules stay in GameState.
class BoardView extends Pane {

    static final int CARD_WIDTH = 90;
    static final int CARD_HEIGHT = 126;
    static final int GAP = 20;
    static final int OVERLAP = 32;
    static final int TOP_ROW_Y = GAP;
    static final int TOP_ROW_X_OFFSET = GAP;
    static final int COLUMNS_Y = TOP_ROW_Y + CARD_HEIGHT + 2 * GAP;

    static final int WIDTH = (GAP * 5) + GameState.COLUMNS * (CARD_WIDTH + GAP);
    static final int HEIGHT = 900;

    // The game being shown.
    private final Game game;

    // Where the mouse was when a drag started.
    private double dragStartX;
    private double dragStartY;

    BoardView(Game game) {
        this.game = game;
        setPrefSize(WIDTH, HEIGHT);
        setStyle("-fx-background-color: #006536;");
    }

    // Clears the board and draws the current position from scratch.
    void draw() {
        getChildren().clear();
        GameState state = game.state;

        // Free cells go in the first four places of the top row.
        for (int i = 0; i < GameState.FREE_CELLS; i++) {
            Card card = state.freeCells[i];
            StackPane cell;
            if (card == null) {
                cell = emptySpace("");
            } else {
                cell = cardFace(card, game.isSelected(Move.Place.FREE_CELL, i, 1));
            }
            place(cell, i, -TOP_ROW_X_OFFSET, TOP_ROW_Y);
            makeClickable(cell, Move.Place.FREE_CELL, i, 1);
            makeDraggable(List.of(cell), Move.Place.FREE_CELL, i);
        }

        // Foundations go in the last four places of the top row.
        for (Card.Suit suit : Card.Suit.values()) {
            int top = state.foundations[suit.ordinal()];
            StackPane pile;
            if (top == 0) {
                pile = emptySpace(symbol(suit));
            } else {
                Card.Rank topRank = Card.Rank.values()[top - 1];
                pile = cardFace(new Card(topRank, suit), false);
            }
            place(pile, GameState.FREE_CELLS + suit.ordinal(), TOP_ROW_X_OFFSET, TOP_ROW_Y);
            makeClickable(pile, Move.Place.FOUNDATION, suit.ordinal(), 1);
        }

        // Columns are drawn top to bottom, so each card overlaps the one before it.
        for (int i = 0; i < GameState.COLUMNS; i++) {
            List<Card> column = state.columns.get(i);
            StackPane base = emptySpace("");
            place(base, i, 0, COLUMNS_Y);
            makeClickable(base, Move.Place.COLUMN, i, 0);

            List<StackPane> cards = new ArrayList<>();
            for (int row = 0; row < column.size(); row++) {
                // Clicking a card picks up that card and every card on top of it.
                int count = column.size() - row;
                StackPane card = cardFace(column.get(row), game.isSelected(Move.Place.COLUMN, i, count));
                place(card, i, 0, COLUMNS_Y + row * OVERLAP);
                makeClickable(card, Move.Place.COLUMN, i, count);
                cards.add(card);
            }

            // Dragging a card also moves every card on top of it.
            for (int row = 0; row < cards.size(); row++) {
                makeDraggable(cards.subList(row, cards.size()), Move.Place.COLUMN, i);
            }
        }

        if (state.isWon()) {
            Text message = text("You win!", 80, Color.WHITE);
            message.setX(WIDTH / 2.0 - message.getLayoutBounds().getWidth() / 2);
            message.setY(HEIGHT / 2.0);
            getChildren().add(message);
        }
    }

    // When this item is clicked, tell the game what was clicked, then redraw the board.
    private void makeClickable(StackPane item, Move.Place place, int index, int count) {
        item.setOnMouseClicked(event -> {
            if (!event.isStillSincePress()) return; // The mouse moved, so this was a drag
            game.click(place, index, count);
            draw();
        });
    }

    // Lets the player drag these cards by the first one. The rest follow it.
    private void makeDraggable(List<StackPane> cards, Move.Place place, int index) {
        if (!game.canPickUp(place, index, cards.size())) return;
        StackPane first = cards.get(0);

        // Mouse pressed: remember where the drag started.
        first.setOnMousePressed(event -> {
            dragStartX = event.getSceneX();
            dragStartY = event.getSceneY();
        });

        // Mouse moving: move the cards by the same distance as the mouse.
        first.setOnMouseDragged(event -> {
            for (StackPane card : cards) {
                card.setTranslateX(event.getSceneX() - dragStartX);
                card.setTranslateY(event.getSceneY() - dragStartY);
                card.setViewOrder(-1); // Draw on top of everything else
            }
        });

        // Mouse released: try the move, then redraw. If it was not allowed the cards go back.
        first.setOnMouseReleased(event -> {
            if (event.isStillSincePress()) return; // The mouse did not move, so this was a click
            double centreX = first.getLayoutX() + first.getTranslateX() + CARD_WIDTH / 2.0;
            double centreY = first.getLayoutY() + first.getTranslateY() + CARD_HEIGHT / 2.0;
            dropAt(centreX, centreY, place, index, cards.size());
            draw();
        });
    }

    // Works out which place the cards were dropped on, then tells the game.
    private void dropAt(double x, double y, Move.Place from, int fromIndex, int count) {

        // Turn pixels into a position from 0 to 7, the opposite of what place() does.
        int position = (int) ((x - GAP * 2.5) / (CARD_WIDTH + GAP));
        position = Math.max(0, Math.min(7, position));

        if (y > COLUMNS_Y - GAP) {
            game.drag(from, fromIndex, count, Move.Place.COLUMN, position);
        } else if (position < GameState.FREE_CELLS) {
            game.drag(from, fromIndex, count, Move.Place.FREE_CELL, position);
        } else {
            game.drag(from, fromIndex, count, Move.Place.FOUNDATION, position - GameState.FREE_CELLS);
        }
    }

    // Puts a card on the board. Position is 0 to 7 from the left, xOffset nudges it by some pixels.
    private void place(StackPane item, int position, int xOffset, int y) {
        item.setLayoutX((GAP * 3) + position * (CARD_WIDTH + GAP) + xOffset);
        item.setLayoutY(y);
        getChildren().add(item);
    }

    // Draws a card: a white rectangle with its name in the corner and a large suit in the middle.
    private StackPane cardFace(Card card, boolean selected) {

        // Selected cards are shaded yellow.
        Color background;
        if (selected) {
            background = Color.rgb(255, 225, 120);
        } else {
            background = Color.rgb(240, 240, 240);
        }

        Color colour;
        if (isRed(card.suit())) {
            colour = Color.rgb(200, 0, 20);
        } else {
            colour = Color.rgb(20, 20, 20);
        }
        String suit = symbol(card.suit());

        Text corner = text(label(card.rank()) + suit, 20, colour);
        corner.setTranslateX(8);
        corner.setTranslateY(4);
        StackPane.setAlignment(corner, Pos.TOP_LEFT);

        return new StackPane(outline(background, Color.BLACK), text(suit, 44, colour), corner);
    }

    // Draws an empty space.
    private StackPane emptySpace(String symbol) {
        Color faded = Color.rgb(255, 255, 255, 0.4);
        return new StackPane(outline(Color.rgb(0, 0, 0, 0.15), faded), text(symbol, 44, faded));
    }

    private Rectangle outline(Color fill, Color border) {
        Rectangle rectangle = new Rectangle(CARD_WIDTH, CARD_HEIGHT, fill);
        rectangle.setStroke(border);
        rectangle.setArcWidth(16);
        rectangle.setArcHeight(16);
        return rectangle;
    }

    private Text text(String words, int size, Color colour) {
        Text text = new Text(words);
        text.setFont(Font.font("System", FontWeight.BOLD, size));
        text.setFill(colour);
        return text;
    }

    private static boolean isRed(Card.Suit suit) {
        return suit == Card.Suit.HEARTS || suit == Card.Suit.DIAMONDS;
    }

    // A, J, Q, K use letters, the rest use their number.
    private static String label(Card.Rank rank) {
        if (rank == Card.Rank.ACE) {
            return "A";
        } else if (rank == Card.Rank.JACK) {
            return "J";
        } else if (rank == Card.Rank.QUEEN) {
            return "Q";
        } else if (rank == Card.Rank.KING) {
            return "K";
        } else {
            return String.valueOf(rank.value);
        }
    }

    private static String symbol(Card.Suit suit) {
        if (suit == Card.Suit.HEARTS) {
            return "♥";
        } else if (suit == Card.Suit.DIAMONDS) {
            return "♦";
        } else if (suit == Card.Suit.CLUBS) {
            return "♣";
        } else {
            return "♠";
        }
    }

}