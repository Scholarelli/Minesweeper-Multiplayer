package MineSweeper;

import javax.swing.*;
import java.nio.channels.SocketChannel;

public class ListaLobbyController implements Controller {
    ListaLobby listaLobby;
    ListaLobbyModel lobby;
    SocketChannel channel;

    @Override
    public JFrame getNewView() {
        this.listaLobby = new ListaLobby();
        return this.listaLobby;
    }

    @Override
    public void disposeOfView() {
        this.listaLobby.dispose();
        this.listaLobby = null;
    }
}