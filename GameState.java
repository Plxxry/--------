public class GameState {
    private final Board board;
    private int currentPlayer;

    public GameState(int rows, int cols) {
        board = new Board(rows, cols);
        initStartPosition();
        currentPlayer = Board.ORANGE;
    }

    private void initStartPosition() {
        int rows = board.getRows();
        int cols = board.getCols();

        // Синие — верхний правый угол 3x3
        for (int r = 0; r < 3; r++) {
            for (int c = cols - 3; c < cols; c++) {
                board.set(r, c, Board.BLUE);
            }
        }

        // Оранжевые — нижний левый угол 3x3
        for (int r = rows - 3; r < rows; r++) {
            for (int c = 0; c < 3; c++) {
                board.set(r, c, Board.ORANGE);
            }
        }
    }

    public Board getBoard() {
        return board;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    // Пока просто перемещает шашку и передаёт ход.
    // Полные правила проверим на этапе 3.
    public void applyMove(Move move) {
        int piece = board.get(move.from.row, move.from.col);

        board.set(move.from.row, move.from.col, Board.EMPTY);
        board.set(move.to.row, move.to.col, piece);

        currentPlayer = (currentPlayer == Board.ORANGE) ? Board.BLUE : Board.ORANGE;
    }

    public void print() {
        board.print();
        System.out.println("Ход: " + (currentPlayer == Board.ORANGE ? "ORANGE (O)" : "BLUE (X)"));
    }
}