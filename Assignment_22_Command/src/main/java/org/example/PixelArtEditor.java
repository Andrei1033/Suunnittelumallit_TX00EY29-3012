package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.example.command.*;
import org.example.model.Cursor;
import org.example.model.Grid;

public class PixelArtEditor extends Application {

    private static final int CELL_SIZE = 60;
    private static final Color ON_COLOR  = Color.BLACK;
    private static final Color OFF_COLOR = Color.WHITE;
    private static final Color CURSOR_BORDER_COLOR = Color.RED;

    private final Grid grid = new Grid();
    private final Cursor cursor = new Cursor(Grid.SIZE, Grid.SIZE);

    private final Rectangle[][] cells = new Rectangle[Grid.SIZE][Grid.SIZE];
    private final Text statusLabel = new Text();
    private final TextArea codeArea = new TextArea();

    private GridPane gridPane;
    private BorderPane root;

    @Override
    public void start(Stage stage) {
        gridPane = buildGrid();
        statusLabel.setFont(Font.font("Monospaced", 14));

        Button createCodeButton = new Button("Create Code");
        // Prevent the button from stealing focus / consuming SPACE
        createCodeButton.setFocusTraversable(false);
        createCodeButton.setOnAction(e -> {
            String code = grid.generateJavaCode();
            new GenerateCodeCommand(grid).execute();

            codeArea.setText(code);
            ClipboardContent content = new ClipboardContent();
            content.putString(code);
            Clipboard.getSystemClipboard().setContent(content);

            statusLabel.setText("Java code generated and copied to clipboard");
            root.requestFocus();
        });

        Button clearButton = new Button("Clear");
        clearButton.setFocusTraversable(false);
        clearButton.setOnAction(e -> {
            clearGrid();
            root.requestFocus();
        });

        HBox controls = new HBox(10, createCodeButton, clearButton, statusLabel);
        controls.setStyle("-fx-padding: 10; -fx-alignment: center;");

        codeArea.setEditable(false);
        codeArea.setPrefRowCount(10);
        codeArea.setPrefColumnCount(50);
        codeArea.setStyle("-fx-font-family: monospace;");

        root = new BorderPane();
        javafx.scene.layout.VBox center = new javafx.scene.layout.VBox(10, gridPane, codeArea);
        center.setStyle("-fx-alignment: center;");

        root.setCenter(center);
        root.setBottom(controls);
        root.setStyle("-fx-padding: 15; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        root.setFocusTraversable(true);

        Scene scene = new Scene(root);

        // Use an EVENT FILTER on the scene so the editor always gets key events
        // FIRST, before any focused control can consume them.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);

        refreshGrid();

        stage.setTitle("Pixel Art Editor - Command Pattern");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        root.requestFocus();
    }

    private GridPane buildGrid() {
        GridPane gp = new GridPane();
        gp.setStyle("-fx-padding: 10;");
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
                rect.setStroke(Color.GRAY);
                rect.setFill(OFF_COLOR);
                final int row = r;
                final int col = c;
                rect.setOnMouseClicked(event -> {
                    moveCursorTo(cursor, row, col);
                    new TogglePixelCommand(grid, cursor).execute();
                    refreshGrid();
                });
                cells[r][c] = rect;
                gp.add(rect, c, r);
            }
        }
        return gp;
    }

    private void handleKey(KeyEvent event) {
        KeyCode code = event.getCode();
        Command command = switch (code) {
            case UP    -> new MoveCursorUpCommand(cursor);
            case DOWN  -> new MoveCursorDownCommand(cursor);
            case LEFT  -> new MoveCursorLeftCommand(cursor);
            case RIGHT -> new MoveCursorRightCommand(cursor);
            case SPACE -> new TogglePixelCommand(grid, cursor);
            default    -> null;
        };

        if (command != null) {
            command.execute();
            refreshGrid();
            event.consume();   // <-- stop buttons/focus traversal from also acting
        }
    }

    private void refreshGrid() {
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                Rectangle rect = cells[r][c];
                rect.setFill(grid.getPixel(r, c) == 1 ? ON_COLOR : OFF_COLOR);
                if (r == cursor.getRow() && c == cursor.getCol()) {
                    rect.setStroke(CURSOR_BORDER_COLOR);
                    rect.setStrokeWidth(3);
                } else {
                    rect.setStroke(Color.GRAY);
                    rect.setStrokeWidth(1);
                }
            }
        }
        statusLabel.setText("Cursor: (" + cursor.getRow() + ", " + cursor.getCol() + ")");
    }

    private void clearGrid() {
        int savedRow = cursor.getRow();
        int savedCol = cursor.getCol();

        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                if (grid.getPixel(r, c) == 1) {
                    moveCursorTo(cursor, r, c);
                    new TogglePixelCommand(grid, cursor).execute();
                }
            }
        }

        moveCursorTo(cursor, savedRow, savedCol);
        refreshGrid();
    }

    private void moveCursorTo(Cursor c, int row, int col) {
        while (c.getRow() > row) new MoveCursorUpCommand(c).execute();
        while (c.getRow() < row) new MoveCursorDownCommand(c).execute();
        while (c.getCol() > col) new MoveCursorLeftCommand(c).execute();
        while (c.getCol() < col) new MoveCursorRightCommand(c).execute();
    }
}