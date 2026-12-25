// класс, представляющий компьютерного игрока в игре в шашки
public class ComputerPlayer {

    // цвет шашек, которыми управляет компьютер
    private final int player;

    // создание компьютерного игрока
    public ComputerPlayer(int player) {
        this.player = player;
    }

    // выбор наиболее выгодного хода
    public Move chooseMove(GameState game) {
        Move[] legalMoves = game.getLegalMoves();

        if (legalMoves.length == 0) {
            return null;
        }

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        // начальные значения для альфа-бета-отсечения
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        // проверка всех доступных ходов
        for (int i = 0; i < legalMoves.length; i++) {
            GameState newGame = game.copy();
            newGame.makeMove(legalMoves[i]);

            int score = minimax(newGame, 3, alpha, beta);

            // сохранение хода с наилучшей оценкой
            if (score > bestScore) {
                bestScore = score;
                bestMove = legalMoves[i];
            }

            if (bestScore > alpha) {
                alpha = bestScore;
            }
        }

        return bestMove;
    }

    // алгоритм minimax с альфа-бета-отсечением
    private int minimax(GameState game, int depth,
                        int alpha, int beta) {

        // завершение поиска при достижении глубины или конца игры
        if (depth == 0 || game.isGameOver()) {
            return game.evaluate(player);
        }

        Move[] legalMoves = game.getLegalMoves();

        if (legalMoves.length == 0) {
            return game.evaluate(player);
        }

        // определение стороны, которая выбирает лучший результат
        boolean maximizing = game.getCurrentPlayer() == player;

        if (maximizing) {
            int maxEval = Integer.MIN_VALUE;

            // поиск максимальной оценки для компьютера
            for (int i = 0; i < legalMoves.length; i++) {
                GameState newGame = game.copy();
                newGame.makeMove(legalMoves[i]);

                int eval = minimax(newGame, depth - 1, alpha, beta);

                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);

                // прекращение поиска бесперспективных вариантов
                if (beta <= alpha) {
                    break;
                }
            }

            return maxEval;

        } else {
            int minEval = Integer.MAX_VALUE;

            // поиск минимальной оценки для противника
            for (int i = 0; i < legalMoves.length; i++) {
                GameState newGame = game.copy();
                newGame.makeMove(legalMoves[i]);

                int eval = minimax(newGame, depth - 1, alpha, beta);

                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                // прекращение поиска бесперспективных вариантов
                if (beta <= alpha) {
                    break;
                }
            }

            return minEval;
        }
    }
}
