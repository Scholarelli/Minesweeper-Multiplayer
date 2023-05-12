package MineSweeper;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;import java.nio.channels.SocketChannel;
import java.util.Observable;

public class ListaLobbyController extends Observable implements Controller, MouseListener {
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
    public void mouseClicked(MouseEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        setChanged();
        if(clickedButton == listaLobby.bottoneIndietro) {
            notifyObservers(Window.Menu);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}