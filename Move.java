// Логика хода: хранение начальной и конечной позиции, конструктор и метод toString для отображения хода

public class Move {
    public final Position from;
    public final Position to;

    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    @Override
    public String toString() {
        return from + " -> " + to;
    }
}