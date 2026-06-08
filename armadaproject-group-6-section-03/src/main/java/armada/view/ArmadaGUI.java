package armada.view;

import armada.model.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Insets;

//import java.util.List;

public class ArmadaGUI extends Application implements ArmadaObserver {
    private Armada game;
    private Button[][] buttonArray;
    private Stage primaryStage;

    private TextField gameNameField;
    private Button newGameBtn, resetBtn, hintBtn, solveBtn;

    private static final Background BLANK = new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY));
    private static final Background WATER = new Background(new BackgroundFill(Color.LIGHTBLUE, CornerRadii.EMPTY, Insets.EMPTY));
    private static final Background SHIP  = new Background(new BackgroundFill(Color.DARKGRAY,  CornerRadii.EMPTY, Insets.EMPTY));

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        GridPane root = new GridPane();
        GridPane boardPane = new GridPane();
        root.add(boardPane, 0, 0);

        VBox controls = createControls(boardPane);
        root.add(controls, 1, 0);

        Scene scene = new Scene(root);
        try {
            String css = getClass().getResource("/styles.css").toExternalForm();
            scene.getStylesheets().add(css);
        } catch (Exception e) {
            System.err.println("WARNING: styles.css not found.");
        }

        stage.setScene(scene);
        stage.setTitle("Armada");
        stage.show();
    }

    private VBox createControls(GridPane boardPane) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        gameNameField = new TextField();
        gameNameField.setPromptText("Enter puzzle filename");

        newGameBtn = new Button("New Game");
        newGameBtn.setPrefWidth(120);
        newGameBtn.setOnAction(e -> startNewGame(boardPane));

        resetBtn = new Button("Reset");
        resetBtn.setPrefWidth(120);
        resetBtn.setOnAction(e -> resetGame(boardPane));
        resetBtn.setDisable(true);

        hintBtn = new Button("Hint");
        hintBtn.setPrefWidth(120);
        hintBtn.setOnAction(e -> showHint());
        hintBtn.setDisable(true);

        solveBtn = new Button("Solve Game");
        solveBtn.setPrefWidth(120);
        solveBtn.setOnAction(e -> solveGame());
        solveBtn.setDisable(true);

        box.getChildren().addAll(
            new Label("Puzzle File:"), 
            gameNameField, 
            newGameBtn, 
            resetBtn, 
            hintBtn, 
            solveBtn
        );
        return box;
    }

    private void startNewGame(GridPane boardPane) {
        String path = gameNameField.getText().trim();
        try {
            game = new Armada(path);
            game.registerObserver(this);
        } catch (ArmadaException ae) {
            showError("Failed to start game", ae.getMessage());
            return;
        }
        boardSetup(boardPane, game.getSize());
        resetBtn.setDisable(false);
        hintBtn.setDisable(false);
        solveBtn.setDisable(false);
        primaryStage.sizeToScene();
    }

    private void resetGame(GridPane boardPane) {
        game.resetGame();
        boardSetup(boardPane, game.getSize());
        boardUpdated();
    }

    private void showHint() {
        if (game.getGameState() == GameState.IN_PROGRESS) {
            Move m = game.getPossibleMoves().get(0);
            highlight(m, Color.GOLD, Color.LIGHTYELLOW);
            applyMoveWithDelay(m);
        }
    }

    private void solveGame() {
        solveBtn.setDisable(true);
        new Thread(() -> {
            // Loop hint-style until puzzle complete
            while (game.getGameState() == GameState.IN_PROGRESS) {
                Move m = game.getPossibleMoves().get(0);
                Platform.runLater(() -> {
                    highlight(m, Color.LIGHTGREEN, Color.LIGHTYELLOW);
                    game.makeMove(m);
                });
                try {
                    Thread.sleep(300);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
            Platform.runLater(() -> solveBtn.setDisable(false));
        }).start();
    }

    private void boardSetup(GridPane boardPane, int size) {
        boardPane.getChildren().clear();
        buttonArray = new Button[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Button b = makeSquare(r, c);
                buttonArray[r][c] = b;
                boardPane.add(b, c, r);
            }
            Label rowLbl = new Label(String.valueOf(game.getRowCounts()[r]));
            rowLbl.setFont(Font.font(16));
            boardPane.add(rowLbl, size, r);
        }
        for (int c = 0; c < size; c++) {
            Label colLbl = new Label(String.valueOf(game.getColCounts()[c]));
            colLbl.setFont(Font.font(16));
            boardPane.add(colLbl, c, size);
        }
    }

    private Button makeSquare(int row, int col) {
        Button b = new Button();
        b.setPrefSize(40, 40);
        b.setBackground(BLANK);
        b.setOnAction(e -> game.makeMove(new Move(row, col)));
        updateSquare(row, col, b);
        return b;
    }

    private void updateSquare(int row, int col, Button b) {
        try {
            BoardSymbol sym = game.getSymbolAt(row, col);
            b.setBackground(
                sym == BoardSymbol.SHIP  ? SHIP  :
                sym == BoardSymbol.WATER ? WATER :
                                            BLANK
            );
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void highlight(Move m, Color borderColor, Color bgColor) {
        Button b = buttonArray[m.getRow()][m.getCol()];
        b.setBorder(new Border(new BorderStroke(borderColor, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(3))));
        b.setBackground(new Background(new BackgroundFill(bgColor, CornerRadii.EMPTY, Insets.EMPTY)));
    }

    private void applyMoveWithDelay(Move m) {
        new Thread(() -> {
            sleep(500);
            Platform.runLater(() -> {
                Button b = buttonArray[m.getRow()][m.getCol()];
                b.setBorder(null);
                game.makeMove(m);
            });
        }).start();
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    @Override
    public void boardUpdated() {
        for (int r = 0; r < game.getSize(); r++) {
            for (int c = 0; c < game.getSize(); c++) {
                updateSquare(r, c, buttonArray[r][c]);
            }
        }

        GameState state = game.getGameState();
        if (state == GameState.WON || state == GameState.NO_MOVES) {
            resetBtn.setDisable(true);
            hintBtn.setDisable(true);
            solveBtn.setDisable(true);
            newGameBtn.setDisable(false);
        }
    }

    @Override
    public void updateBoard(int fromRow, int fromCol, int toRow, int toCol) {
        updateSquare(toRow, toCol, buttonArray[toRow][toCol]);
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}