package org.example.command;

import org.example.model.Cursor;
import org.example.model.Grid;

public class TogglePixelCommand implements Command {
    private final Grid grid;
    private final Cursor cursor;

    public TogglePixelCommand(Grid grid, Cursor cursor) {
        this.grid = grid;
        this.cursor = cursor;
    }

    @Override
    public void execute() {
        grid.togglePixel(cursor.getRow(), cursor.getCol());
    }
}