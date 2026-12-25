import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() { // очередность отрисовки
            @Override
            public void run() {
                new GameFrame(); // создаем окно игры
            }
        });
        GameState game = new GameState(8, 8);

    Move[] moves = game.getLegalMoves();

        System.out.println("Доступные ходы: " + moves.length);

        for (int i = 0; i < moves.length; i++) {
            System.out.println(moves[i]);
        }
    }
}