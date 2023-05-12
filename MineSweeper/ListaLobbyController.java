package MineSweeper;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;import java.nio.channels.SocketChannel;
import java.util.Observable;

public class ListaLobbyController extends Observable implements Controller, ActionListener {
    ListaLobby listaLobby;
    ListaLobbyModel lobby;
    SocketChannel channel;

    @Override
    public JFrame getNewView() {
        this.listaLobby = new ListaLobby();
        this.listaLobby.addController(this);
        return this.listaLobby;
    }

    @Override
    public void disposeOfView() {
        this.listaLobby.dispose();
        this.listaLobby = null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        setChanged();
        if(clickedButton == listaLobby.bottoneIndietro) {
            notifyObservers(Window.Menu);
        }
    }
}