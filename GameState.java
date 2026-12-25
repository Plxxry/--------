
public class GameState {

    // основные параметры игры
    public static final int PIECES_PER_PLAYER = 9;
    public static final int MAX_MOVES = 3 * PIECES_PER_PLAYER;

    // игровое поле и данные текущей партии
    private final Board board;
    private int currentPlayer;
    private int orangeMoves;
    private int blueMoves;
    private int winner;

    // создание новой игры и начальной расстановки шашек
    public GameState(int rows, int cols) {
        board = new Board(rows, cols);
        initStartPosition();

        currentPlayer = Board.ORANGE;
        orangeMoves = 0;
        blueMoves = 0;
        winner = Board.EMPTY;
    }

    // создание копии состояния игры
    public GameState(GameState other) {
        board = other.board.copy();

        currentPlayer = other.currentPlayer;
        orangeMoves = other.orangeMoves;
        blueMoves = other.blueMoves;
        winner = other.winner;
    }

    // получение копии текущего состояния
    public GameState copy() {
        return new GameState(this);
    }

    // расстановка шашек в начальных углах
    private void initStartPosition() {
        int rows = board.getRows();
        int cols = board.getCols();

        // начальная расстановка синих шашек
        for (int r = 0; r < 3; r++) {
            for (int c = cols - 3; c < cols; c++) {
                board.set(r, c, Board.BLUE);
            }
        }

        // начальная расстановка оранжевых шашек
        for (int r = rows - 3; r < rows; r++) {
            for (int c = 0; c < 3; c++) {
                board.set(r, c, Board.ORANGE);
            }
        }
    }

    // получение игрового поля
    public Board getBoard() {
        return board;
    }

    // получение игрока, который должен ходить
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    // получение количества ходов оранжевого игрока
    public int getOrangeMoves() {
        return orangeMoves;
    }

    // получение количества ходов синего игрока
    public int getBlueMoves() {
        return blueMoves;
    }

    // получение победителя
    public int getWinner() {
        return winner;
    }

    // проверка окончания партии
    public boolean isGameOver() {
        return winner != Board.EMPTY;
    }

    // проверка нахождения клетки в начальном доме игрока
    public boolean isHome(int player, int r, int c) {
        if (player == Board.ORANGE) {
            return r >= board.getRows() - 3 && c < 3;
        } else {
            return r < 3 && c >= board.getCols() - 3;
        }
    }

    // проверка нахождения клетки в доме противника
    public boolean isOpponentHome(int player, int r, int c) {
        if (player == Board.ORANGE) {
            return r < 3 && c >= board.getCols() - 3;
        } else {
            return r >= board.getRows() - 3 && c < 3;
        }
    }

    // проверка правильности направления движения
    private boolean hasCorrectDirection(int player, int fromRow, int fromCol,
                                        int toRow, int toCol) {
        if (player == Board.ORANGE) {
            return toRow <= fromRow && toCol >= fromCol;
        }

        return toRow >= fromRow && toCol <= fromCol;
    }

    // проверка допустимости хода по правилам игры
    public boolean isMoveValid(Move move) {
        if (move == null || move.from == null || move.to == null) {
            return false;
        }

        if (winner != Board.EMPTY) return false;

        int fr = move.from.row;
        int fc = move.from.col;
        int tr = move.to.row;
        int tc = move.to.col;

        // проверка координат и содержимого клеток
        if (!board.inBounds(fr, fc) || !board.inBounds(tr, tc)) return false;
        if (board.get(fr, fc) != currentPlayer) return false;
        if (board.get(tr, tc) != Board.EMPTY) return false;
        if (fr == tr && fc == tc) return false;

        // шашку из дома противника перемещать нельзя
        if (isOpponentHome(currentPlayer, fr, fc)) return false;

        // проверка направления движения к противоположному углу
        if (!hasCorrectDirection(currentPlayer, fr, fc, tr, tc)) {
            return false;
        }

        // проверка обычного перемещения на одну клетку
        int drTotal = Math.abs(tr - fr);
        int dcTotal = Math.abs(tc - fc);

        if (drTotal + dcTotal == 1) {
            return true;
        }

        // проверка возможности последовательных прыжков
        boolean[][] visited = new boolean[board.getRows()][board.getCols()];
        visited[fr][fc] = true;

        return canJump(fr, fc, tr, tc, visited);
    }

    // рекурсивная проверка последовательности прыжков
    private boolean canJump(int r, int c, int tr, int tc,
                            boolean[][] visited) {
        int[][] dirs;

        // разрешенные направления прыжков для текущего игрока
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

            // проверка выхода за границы доски
            if (!board.inBounds(middleRow, middleCol)) {
                continue;
            }

            if (!board.inBounds(nextRow, nextCol)) {
                continue;
            }

            // проверка наличия шашки для перепрыгивания
            if (board.get(middleRow, middleCol) == Board.EMPTY) {
                continue;
            }

            // место приземления должно быть свободным
            if (board.get(nextRow, nextCol) != Board.EMPTY) {
                continue;
            }

            // запрет повторного посещения клетки
            if (visited[nextRow][nextCol]) {
                continue;
            }

            visited[nextRow][nextCol] = true;

            // проверка достижения конечной позиции
            if (nextRow == tr && nextCol == tc) {
                return true;
            }

            // поиск следующего прыжка
            if (canJump(nextRow, nextCol, tr, tc, visited)) {
                return true;
            }

            visited[nextRow][nextCol] = false;
        }

        return false;
    }

    // получение массива всех допустимых ходов текущего игрока
    public Move[] getLegalMoves() {
        Move[] moves = new Move[
                board.getRows() * board.getCols()
                        * board.getRows() * board.getCols()
        ];

        int count = 0;

        if (isGameOver()) {
            return new Move[0];
        }

        // перебор всех клеток доски
        for (int r1 = 0; r1 < board.getRows(); r1++) {
            for (int c1 = 0; c1 < board.getCols(); c1++) {

                // поиск шашек текущего игрока
                if (board.get(r1, c1) != currentPlayer) {
                    continue;
                }

                // перебор возможных клеток назначения
                for (int r2 = 0; r2 < board.getRows(); r2++) {
                    for (int c2 = 0; c2 < board.getCols(); c2++) {
                        Move move = new Move(
                                new Position(r1, c1),
                                new Position(r2, c2)
                        );

                        // добавление только допустимых ходов
                        if (isMoveValid(move)) {
                            moves[count] = move;
                            count++;
                        }
                    }
                }
            }
        }

        // создание массива без пустых элементов
        Move[] result = new Move[count];

        for (int i = 0; i < count; i++) {
            result[i] = moves[i];
        }

        return result;
    }

    // оценка позиции с точки зрения выбранного игрока
    public int evaluate(int player) {
        if (winner == player) {
            return 100000;
        }

        if (winner != Board.EMPTY) {
            return -100000;
        }

        int myScore = 0;
        int enemyScore = 0;

        // анализ расположения всех шашек
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                int piece = board.get(r, c);

                if (piece == Board.EMPTY) {
                    continue;
                }

                int distance;

                // расчет расстояния оранжевой шашки до цели
                if (piece == Board.ORANGE) {
                    distance = Math.max(0, r - 2)
                            + Math.max(0, 5 - c);
                } else {
                    // расчет расстояния синей шашки до цели
                    distance = Math.max(0, 5 - r)
                            + Math.max(0, c - 2);
                }

                int score = -distance * 10;

                // дополнительная оценка за попадание в дом противника
                if (isOpponentHome(piece, r, c)) {
                    score += 50;
                }

                // разделение оценки своих и чужих шашек
                if (piece == player) {
                    myScore += score;
                } else {
                    enemyScore += score;
                }
            }
        }

        return myScore - enemyScore;
    }

    // выполнение хода после проверки его допустимости
    public boolean makeMove(Move move) {
        if (!isMoveValid(move)) return false;

        applyMove(move);
        return true;
    }

    // изменение доски и проверка условий окончания партии
    private void applyMove(Move move) {
        int piece = board.get(move.from.row, move.from.col);

        board.set(move.from.row, move.from.col, Board.EMPTY);
        board.set(move.to.row, move.to.col, piece);

        int justMoved = currentPlayer;

        // подсчет ходов каждого игрока
        if (justMoved == Board.ORANGE) {
            orangeMoves++;
        } else {
            blueMoves++;
        }

        // проверка достижения противоположного дома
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

        // передача хода другому игроку
        currentPlayer = (currentPlayer == Board.ORANGE)
                ? Board.BLUE : Board.ORANGE;
    }

    // проверка нахождения всех шашек игрока в доме противника
    private boolean allPiecesInOpponentHome(int player) {
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.get(r, c) == player
                        && !isOpponentHome(player, r, c)) {
                    return false;
                }
            }
        }

        return true;
    }

    // проверка наличия шашек игрока в собственном доме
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
