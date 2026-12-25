import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() { // очередность отрисовки
            @Override
            public void run() {
                new GameFrame(); // создаем окно игры
            }
        });
    }
}