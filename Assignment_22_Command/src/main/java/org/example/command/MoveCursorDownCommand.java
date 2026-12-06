package org.example.command;

import org.example.model.Cursor;

public class MoveCursorDownCommand implements Command {
    private final Cursor cursor;

    public MoveCursorDownCommand(Cursor cursor) {
        this.cursor = cursor;
    }

    @Override
    public void execute() {
        cursor.moveDown();
    }
}