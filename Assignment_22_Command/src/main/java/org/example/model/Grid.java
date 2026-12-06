package org.example.model;

public class Grid {
    public static final int SIZE = 8;
    private final int[][] pixels = new int[SIZE][SIZE];

    public int getPixel(int row, int col) {
        return pixels[row][col];
    }

    public void togglePixel(int row, int col) {
        pixels[row][col] = pixels[row][col] == 0 ? 1 : 0;
    }

    public int[][] getPixels() {
        return pixels;
    }

    public String generateJavaCode() {
        StringBuilder sb = new StringBuilder();
        sb.append("int[][] pixelArt = {\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append("    {");
            for (int c = 0; c < SIZE; c++) {
                sb.append(pixels[r][c]);
                if (c < SIZE - 1) sb.append(", ");
            }
            sb.append("}");
            if (r < SIZE - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("};");
        return sb.toString();
    }
}
