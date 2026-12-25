// класс для отслеживания позиции на доске с координатами строки и столбца
public class Position {

    // координаты строки и столбца
    public final int row;
    public final int col;

    // создание позиции на игровом поле
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // преобразование координат в удобный формат
    @Override
    public String toString() {
        return "(" + (row + 1) + ", " + (col + 1) + ")";
    }
}
