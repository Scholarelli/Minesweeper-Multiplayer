package Client;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;

public class LobbyController extends Observable implements Controller, ActionListener, MouseListener {
    Lobby lobby;
    LobbyModel model;
    ServerCommunicator server;

    LobbyController(ServerCommunicator server) {
        this.server = server;
    }

    private void updatePlayers() {
        SwingWorker worker = new SwingWorker() {
            ArrayList<String[]> players;
            @Override
            public Object doInBackground() throws Exception {
                players = server.getPlayers();
                return null;
            }

            @Override
            protected void done() {
                super.done();
                model.update(players);
            }
        };
        worker.execute();
    }

    @Override
    public JFrame getNewView() {
        this.lobby = new Lobby();
        this.model = new LobbyModel();
        this.lobby.addController(this);
        this.lobby.addListController(this);
        this.model.you = server.username;
        return this.lobby;
    }

    @Override
    public void disposeOfView() {
        this.lobby.dispose();
        this.lobby = null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            handleButton((JButton) e.getSource());
        }
    }

    public void handleButton(JButton button) {
        if(button == lobby.BottoneIndietro) {
            setChanged();
            server.leaveLobby();
            notifyObservers(Window.Menu);
        }
    }


    @Override
    public void mouseClicked(MouseEvent e) {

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