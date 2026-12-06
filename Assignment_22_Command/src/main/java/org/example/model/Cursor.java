package org.example.model;

public class Cursor {
    private int row;
    private int col;
    private final int maxRows;
    private final int maxCols;

    public Cursor(int maxRows, int maxCols) {
        this.maxRows = maxRows;
        this.maxCols = maxCols;
        this.row = 0;
        this.col = 0;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public void moveUp()    { if (row > 0) row--; }
    public void moveDown()  { if (row < maxRows - 1) row++; }
    public void moveLeft()  { if (col > 0) col--; }
    public void moveRight() { if (col < maxCols - 1) col++; }
}