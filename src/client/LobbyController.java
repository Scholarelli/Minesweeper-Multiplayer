package client;

import com.fasterxml.jackson.core.JsonProcessingException;
import request.InitializeFieldRequest;
import request.Message;
import request.MessageFactory;
import request.Success;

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
    PlayersListener playersListener;

    class PlayersListener extends SwingWorker {
        ArrayList<String[]> players;

        PlayersListener() {
            players = server.getPlayers();
            if(players != null && model != null) model.update(players);
        }
        @Override
        public Object doInBackground() throws Exception {
            while (true) {
                String serverMessage = server.getMessage();
                if (serverMessage == null) continue;
                System.out.println(serverMessage);
                Message message;
                try {
                   message = MessageFactory.getMessage(serverMessage);
                } catch (JsonProcessingException e) {
                    continue;
                }
                if (message instanceof Success) {
                    Success success = (Success)  message;
                    if (success.message.equals("admin")) {
                        server.admin = true;
                    }
                    players = server.getPlayers();
                }
                else if (message instanceof InitializeFieldRequest) {
                    setChanged();
                    server.setInitializeFieldRequest((InitializeFieldRequest) message);
                    notifyObservers(Window.Game);
                    return null;
                }
                if(model == null) {
                    return null;
                }
                if(players != null) model.update(players);
            }
        }

        protected void done() {
            super.done();
            System.out.println("PlayerListener says goodbye");
        }
    }

    LobbyController(ServerCommunicator server) {
        this.server = server;
    }

    @Override
    public JFrame getNewView() {
        this.lobby = new Lobby();
        this.model = new LobbyModel();
        this.lobby.addController(this);
        this.lobby.addListController(this);
        this.model.you = server.username;
        this.model.addObserver(this.lobby);
        this.playersListener = new PlayersListener();
        playersListener.execute();
        return this.lobby;
    }

    @Override
    public void disposeOfView() {
        this.lobby.dispose();
        this.model = null;
        this.lobby = null;
        this.playersListener.cancel(false);
        this.playersListener = null;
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
        } else if (button == lobby.BottoneInizio) {
            if(!server.admin) {
                JOptionPane.showMessageDialog(this.lobby, "Permesso negato");
                return;
            }
            setChanged();
            notifyObservers(Window.Game);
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