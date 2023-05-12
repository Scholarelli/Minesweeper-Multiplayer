package MineSweeper;

public class Main {
    public static void main(String[] args) {
//        new WindowSwitcher();
        Campo campo = new Campo(5, 5, 10);
        campo.rivelaTutto();
        campo.toString();
    }
}