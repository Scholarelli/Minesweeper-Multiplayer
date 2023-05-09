package MineSweeper;

public class Main {
    public static void main(String[] args) {
        Campo campo =new Campo(30, 30 ,30);
        Gioco gioco = new Gioco(50, 50);
        GiocoController giocoController = new GiocoController(campo, gioco);
        gioco.addMouseListenerButtons(giocoController);
    }
}