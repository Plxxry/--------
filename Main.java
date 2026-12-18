public class Main {
    public static void main(String[] args) {
        GameState game = new GameState(8, 8);
        game.print();

        Move move = new Move(new Position(5, 0), new Position(4, 0));
        System.out.println("Выполняем ход: " + move);

        game.applyMove(move);
        game.print();
    }
}