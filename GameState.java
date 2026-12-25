public class GameState {
    public static final int PIECES_PER_PLAYER = 9;
    public static final int MAX_MOVES = 3 * PIECES_PER_PLAYER;

    private final Board board;
    private int currentPlayer;
    private int orangeMoves;
    private int blueMoves;
    private int winner; // 0 — игра идёт, иначе Board.ORANGE / Board.BLUE

    public GameState(int rows, int cols) {
        board = new Board(rows, cols);
        initStartPosition();
        currentPlayer = Board.ORANGE;
        orangeMoves = 0;
        blueMoves = 0;
        winner = 0;
    }

    public GameState(GameState other) {
        board = other.board.copy();

        currentPlayer = other.currentPlayer;
        orangeMoves = other.orangeMoves;
        blueMoves = other.blueMoves;
        winner = other.winner;
    }

    public GameState copy() {
        return new GameState(this);
    }


    private void initStartPosition() {
        int rows = board.getRows();
        int cols = board.getCols();

        for (int r = 0; r < 3; r++) {
            for (int c = cols - 3; c < cols; c++) {
                board.set(r, c, Board.BLUE);
            }
        }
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

    public int getOrangeMoves() {
        return orangeMoves;
    }

    public int getBlueMoves() {
        return blueMoves;
    }

    public int getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return winner != 0;
    }

    // Свой дом игрока
    public boolean isHome(int player, int r, int c) {
        if (player == Board.ORANGE) {
            return r >= board.getRows() - 3 && c < 3;
        } else {
            return r < 3 && c >= board.getCols() - 3;
        }
    }

    // Дом противника — то есть цель игрока
    public boolean isOpponentHome(int player, int r, int c) {
        if (player == Board.ORANGE) {
            return r < 3 && c >= board.getCols() - 3;
        } else {
            return r >= board.getRows() - 3 && c < 3;
        }
    }

    // Проверка правил хода
    public boolean isMoveValid(Move move) {
        if (move == null || move.from == null || move.to == null) return false;
        if (winner != 0) return false;

        int fr = move.from.row, fc = move.from.col;
        int tr = move.to.row, tc = move.to.col;

        if (!board.inBounds(fr, fc) || !board.inBounds(tr, tc)) return false;
        if (board.get(fr, fc) != currentPlayer) return false;
        if (board.get(tr, tc) != Board.EMPTY) return false;
        if (fr == tr && fc == tc) return false;

        // из дома противника двигать нельзя
        if (isOpponentHome(currentPlayer, fr, fc)) return false;

        // Направление только к углу противника:
        // оранжевые — вверх (row-) и вправо (col+)
        // синие — вниз (row+) и влево (col-)
        if (currentPlayer == Board.ORANGE) {
            if (tr > fr || tc < fc) return false;
        } else {
            if (tr < fr || tc > fc) return false;
        }

        // Простой шаг на 1 клетку
        int drTotal = Math.abs(tr - fr);
        int dcTotal = Math.abs(tc - fc);
        if (drTotal + dcTotal == 1) {
            return true;
        }

        // Цепочка прыжков (с возможными поворотами)
        boolean[][] visited = new boolean[board.getRows()][board.getCols()];
        visited[fr][fc] = true;

        return canJump(fr, fc, tr, tc, visited);
    }

    
    private boolean canJump(int r, int c, int tr, int tc, boolean[][] visited) {

        int[][] dirs;

        if (currentPlayer == Board.ORANGE) {
            dirs = new int[][]{{-1, 0}, {0, 1}};
        } else {
            dirs = new int[][]{{1, 0}, {0, -1}};
        }

        for (int i = 0; i < dirs.length; i++) {
            int dr = dirs[i][0];
            int dc = dirs[i][1];

            int middleRow = r + dr;
            int middleCol = c + dc;

            int nextRow = r + 2 * dr;
            int nextCol = c + 2 * dc;

            if (!board.inBounds(middleRow, middleCol)) {
                continue;
            }

            if (!board.inBounds(nextRow, nextCol)) {
                continue;
            }

            // Между шашкой и местом приземления
            // должна находиться другая шашка.
            if (board.get(middleRow, middleCol) == Board.EMPTY) {
                continue;
            }

            // Место приземления должно быть свободным.
            if (board.get(nextRow, nextCol) != Board.EMPTY) {
                continue;
            }

            if (visited[nextRow][nextCol]) {
                continue;
            }

            visited[nextRow][nextCol] = true;

            // Проверяем, достигли ли нужной клетки.
            if (nextRow == tr && nextCol == tc) {
                return true;
            }

            // Пробуем совершить следующий прыжок.
            if (canJump(nextRow, nextCol, tr, tc, visited)) {
                return true;
            }

            visited[nextRow][nextCol] = false;
        }

        return false;
    }

    public Move[] getLegalMoves() {

        // Максимальное количество возможных пар клеток.
        Move[] moves = new Move[
            board.getRows() * board.getCols()
            * board.getRows() * board.getCols()
        ];

        int count = 0;

        if (isGameOver()) {
            return new Move[0];
        }

        // Перебираем все клетки доски.
        for (int r1 = 0; r1 < board.getRows(); r1++) {
            for (int c1 = 0; c1 < board.getCols(); c1++) {

                // Нас интересуют только свои шашки.
                if (board.get(r1, c1) != currentPlayer) {
                    continue;
                }

                // Проверяем все возможные клетки назначения.
                for (int r2 = 0; r2 < board.getRows(); r2++) {
                    for (int c2 = 0; c2 < board.getCols(); c2++) {

                        Move move = new Move(
                            new Position(r1, c1),
                            new Position(r2, c2)
                        );

                        if (isMoveValid(move)) {
                            moves[count] = move;
                            count++;
                        }
                    }
                }
            }
        }

        // Создаём массив точного размера.
        Move[] result = new Move[count];

        for (int i = 0; i < count; i++) {
            result[i] = moves[i];
        }

        return result;
    }


    public int evaluate(int player) {

        // Проверяем, закончилась ли игра.
        if (winner == player) {
            return 100000;
        }

        if (winner != Board.EMPTY) {
            return -100000;
        }

        int myScore = 0;
        int enemyScore = 0;

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {

                int piece = board.get(r, c);

                if (piece == Board.EMPTY) {
                    continue;
                }

                int distance;

                if (piece == Board.ORANGE) {

                    // Расстояние оранжевой шашки до верхнего правого дома.
                    distance = Math.max(0, r - 2)
                            + Math.max(0, 5 - c);

                } else {

                    // Расстояние синей шашки до нижнего левого дома.
                    distance = Math.max(0, 5 - r)
                            + Math.max(0, c - 2);
                }

                int score = -distance * 10;

                // Дополнительные очки за попадание в дом противника.
                if (isOpponentHome(piece, r, c)) {
                    score += 50;
                }

                if (piece == player) {
                    myScore += score;
                } else {
                    enemyScore += score;
                }
            }
        }

        return myScore - enemyScore;
    }


    // Пытается выполнить ход с проверкой правил. Возвращает true, если ход принят.
    public boolean makeMove(Move move) {
        if (!isMoveValid(move)) return false;
        applyMove(move);
        return true;
    }

    private void applyMove(Move move) {
        int piece = board.get(move.from.row, move.from.col);
        board.set(move.from.row, move.from.col, Board.EMPTY);
        board.set(move.to.row, move.to.col, piece);

        int justMoved = currentPlayer;
        if (justMoved == Board.ORANGE) {
            orangeMoves++;
        } else {
            blueMoves++;
        }

        // Проверка победы
        if (allPiecesInOpponentHome(justMoved)) {
            winner = justMoved;
        } else if (justMoved == Board.ORANGE
                && orangeMoves >= MAX_MOVES
                && hasPiecesInHome(Board.ORANGE)) {
            winner = Board.BLUE;
        } else if (justMoved == Board.BLUE
                && blueMoves >= MAX_MOVES
                && hasPiecesInHome(Board.BLUE)) {
            winner = Board.ORANGE;
        }

        currentPlayer = (currentPlayer == Board.ORANGE) ? Board.BLUE : Board.ORANGE;
    }

    private boolean allPiecesInOpponentHome(int player) {
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.get(r, c) == player && !isOpponentHome(player, r, c)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasPiecesInHome(int player) {
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.get(r, c) == player && isHome(player, r, c)) {
                    return true;
                }
            }
        }
        return false;
    }
}