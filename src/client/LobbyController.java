package client;

import com.fasterxml.jackson.core.JsonProcessingException;
import request.*;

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
            try {
                players = server.getPlayers();
                model.update(players);
            } catch (ServerException e) {
                System.err.println(e.getMessage());
            }
        }
        @Override
        public Object doInBackground() {
            while (true) {
                Message message;
                try {
                    String serverMessage = server.getMessage();
                    message = MessageFactory.getMessage(serverMessage);
                } catch (ServerException | JsonProcessingException e) {
                    System.err.println(e.getMessage());
                    continue;
                }
                if (message instanceof Success) {
                    Success success = (Success)  message;
                    if (success.message.equals("admin")) {
                        server.admin = true;
                    }
                    try {
                        players = server.getPlayers();
                    } catch (ServerException e) {
                        System.out.println("wow");
                        System.err.println(e.getMessage());
                    }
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
        if(playersListener != null) cancelPlayerListener();
    }

    private void cancelPlayerListener() {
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
            try {
                server.leaveLobby();
                server.disconnect();
            } catch (ServerException e) {
                WindowSwitcher.showError(this.lobby, e);
                setChanged();
                notifyObservers(Window.Menu);
            }
            setChanged();
            notifyObservers(Window.Menu);
        } else if (button == lobby.BottoneInizio) {
            if(!server.admin) {
                WindowSwitcher.showError(this.lobby, "Permesso Negato");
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