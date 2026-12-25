// Конструктор доски, методы доступа к клеткам, проверка границ, отрисовка доски

public class Board {
    public static final int EMPTY = 0;
    public static final int ORANGE = 1;
    public static final int BLUE = 2;

    private final int rows;
    private final int cols;
    private final int[][] cells;

    public Board(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Размеры доски должны быть положительными");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new int[rows][cols];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public int get(int r, int c) {
        return cells[r][c];
    }

    public void set(int r, int c, int value) {
        cells[r][c] = value;
    }

    public void print() {
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            System.out.print((c + 1) + " ");
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.print((r + 1) + ": ");
            for (int c = 0; c < cols; c++) {
                System.out.print(symbol(cells[r][c]) + " ");
            }
            System.out.println();
        }
    }

    private char symbol(int value) {
        if (value == ORANGE) return 'O';
        if (value == BLUE) return 'X';
        return '.';
    }

    public Board copy() {
        Board newBoard = new Board(rows, cols);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                newBoard.set(r, c, cells[r][c]);
            }
        }

        return newBoard;
    }

}