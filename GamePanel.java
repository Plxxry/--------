// главный класс панели игры, отвечающий за отображение игрового поля и обработку действий игрока
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class GamePanel extends JPanel {

    // размеры клетки и отступ от краев панели
    private static final int CELL_SIZE = 80;
    private static final int PADDING = 40;

    // игровые объекты и выбранные позиции
    private final GameState game;
    private final ComputerPlayer computer;
    private Position selected;
    private Position cursor;

    // создание панели и настройка управления
    public GamePanel() {
        game = new GameState(8, 8);
        computer = new ComputerPlayer(Board.BLUE);
        cursor = new Position(5, 0);

        // расчет размеров панели
        int w = game.getBoard().getCols() * CELL_SIZE + 2 * PADDING;
        int h = game.getBoard().getRows() * CELL_SIZE + 2 * PADDING;

        setPreferredSize(new Dimension(w, h));
        setBackground(Color.WHITE);
        setFocusable(true);

        // обработка нажатий мыши
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();

                // преобразование координат мыши в позицию клетки
                Position p = pixelToCell(e.getX(), e.getY());

                if (p == null) return;

                cursor = p;
                handleSelectOrMove(p);
                repaint();
            }
        });

        // обработка нажатий клавиатуры
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
                repaint();
            }
        });
    }

    // преобразование координат экрана в координаты клетки
    private Position pixelToCell(int x, int y) {
        int boardWidth = game.getBoard().getCols() * CELL_SIZE;
        int boardHeight = game.getBoard().getRows() * CELL_SIZE;

        // проверка попадания курсора в игровое поле
        if (x < PADDING || x >= PADDING + boardWidth
                || y < PADDING || y >= PADDING + boardHeight) {
            return null;
        }

        int col = (x - PADDING) / CELL_SIZE;
        int row = (y - PADDING) / CELL_SIZE;

        return new Position(row, col);
    }

    // обработка перемещения курсора и выбора клетки с клавиатуры
    private void handleKey(int code) {
        int rows = game.getBoard().getRows();
        int cols = game.getBoard().getCols();

        switch (code) {
            case KeyEvent.VK_UP:
                cursor = new Position(Math.max(0, cursor.row - 1), cursor.col);
                break;

            case KeyEvent.VK_DOWN:
                cursor = new Position(Math.min(rows - 1, cursor.row + 1), cursor.col);
                break;

            case KeyEvent.VK_LEFT:
                cursor = new Position(cursor.row, Math.max(0, cursor.col - 1));
                break;

            case KeyEvent.VK_RIGHT:
                cursor = new Position(cursor.row, Math.min(cols - 1, cursor.col + 1));
                break;

            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                handleSelectOrMove(cursor);
                break;

            case KeyEvent.VK_ESCAPE:
                selected = null;
                break;
        }
    }

    // выбор шашки и выполнение хода игрока
    private void handleSelectOrMove(Position clicked) {
        if (game.isGameOver()) return;

        // игрок может управлять только оранжевыми шашками
        if (game.getCurrentPlayer() == Board.BLUE) {
            return;
        }

        int cell = game.getBoard().get(clicked.row, clicked.col);

        // выбор шашки игрока
        if (selected == null) {
            if (cell == game.getCurrentPlayer()) {
                selected = clicked;
            }
            return;
        }

        // отмена выбора или выбор другой своей шашки
        if (selected.row == clicked.row && selected.col == clicked.col) {
            selected = null;
        } else if (cell == game.getCurrentPlayer()) {
            selected = clicked;
        } else {
            // создание и проверка хода игрока
            Move move = new Move(selected, clicked);

            if (game.makeMove(move)) {
                selected = null;

                // проверка окончания игры после хода игрока
                if (game.isGameOver()) {
                    showWinner();
                    return;
                }

                // выполнение хода компьютера
                if (game.getCurrentPlayer() == Board.BLUE) {
                    Move computerMove = computer.chooseMove(game);

                    if (computerMove != null) {
                        game.makeMove(computerMove);
                    }

                    // проверка окончания игры после хода компьютера
                    if (game.isGameOver()) {
                        showWinner();
                    }
                }
            }
        }
    }

    // отрисовка игрового поля и всех элементов интерфейса
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Board board = game.getBoard();
        int rows = board.getRows();
        int cols = board.getCols();

        // отображение текущего игрока и выбранной шашки
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 18));

        String status = "Ход: "
                + (game.getCurrentPlayer() == Board.ORANGE
                ? "Оранжевые" : "Синие");

        if (selected != null) {
            status += "  |  Выбрана шашка " + selected.toString();
        }

        g2.drawString(status, PADDING, PADDING - 15);

        // отображение нумерации строк и столбцов
        g2.setFont(new Font("Arial", Font.PLAIN, 14));
        g2.setColor(Color.DARK_GRAY);

        for (int c = 0; c < cols; c++) {
            g2.drawString(String.valueOf(c + 1),
                    PADDING + c * CELL_SIZE + CELL_SIZE / 2 - 5,
                    PADDING - 2);
        }

        for (int r = 0; r < rows; r++) {
            g2.drawString(String.valueOf(r + 1),
                    10,
                    PADDING + r * CELL_SIZE + CELL_SIZE / 2 + 5);
        }

        // отрисовка клеток, шашек и выделения
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = PADDING + c * CELL_SIZE;
                int y = PADDING + r * CELL_SIZE;

                // чередование цветов клеток
                g2.setColor(((r + c) % 2 == 0)
                        ? new Color(0xF0, 0xE6, 0xD0)
                        : new Color(0xC8, 0xB8, 0x9C));

                g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                // отрисовка шашки в занятой клетке
                int value = board.get(r, c);

                if (value != Board.EMPTY) {
                    g2.setColor(value == Board.ORANGE
                            ? new Color(0xFF, 0x99, 0x00)
                            : new Color(0x30, 0x40, 0xC0));

                    g2.fillOval(x + 10, y + 10,
                            CELL_SIZE - 20, CELL_SIZE - 20);
                }

                // выделение выбранной шашки
                if (selected != null
                        && selected.row == r && selected.col == c) {
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(4));
                    g2.drawOval(x + 6, y + 6,
                            CELL_SIZE - 12, CELL_SIZE - 12);
                }

                // отображение текущего положения курсора
                if (cursor != null
                        && cursor.row == r && cursor.col == c) {
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(x + 2, y + 2,
                            CELL_SIZE - 4, CELL_SIZE - 4);
                }
            }
        }
    }

    // отображение сообщения о победителе
    private void showWinner() {
        String message;

        if (game.getWinner() == Board.ORANGE) {
            message = "Поздравляем! Вы победили!";
        } else {
            message = "Компьютер победил!";
        }

        JOptionPane.showMessageDialog(
                this,
                message,
                "Игра окончена",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
