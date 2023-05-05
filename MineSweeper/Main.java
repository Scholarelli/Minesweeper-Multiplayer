package MineSweeper;

public class Main {
    public static void main(String[] args) {
        Campo campo =new Campo();
        Gioco gioco = new Gioco(10, 10);
        GiocoController giocoController = new GiocoController(campo, gioco);
        gioco.addMouseListenerButtons(giocoController);
    }
}