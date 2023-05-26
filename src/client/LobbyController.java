package client;

import request.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Observable;

public class LobbyController extends Observable implements Controller, ActionListener, MouseListener {
    LobbyView lobby;
    LobbyModel model;
    ServerSender serverSender;
    ServerConnection server;
    MessageGetter listener;


    LobbyController(ServerSender serverSender, ServerConnection serverConnection) {
        this.serverSender = serverSender;
        this.server = serverConnection;
    }

    public void setModel(JoinSuccess success) {
        this.model.username = success.getNewPlayer().username;
        this.model.admin = success.getNewPlayer().admin;
        this.model.lobbyName = success.getLobbyName();
        this.model.update(success.getPlayers());
    }
    @Override
    public JFrame getNewView() {
        this.model = new LobbyModel();
        this.lobby = new LobbyView();
        this.lobby.addController(this);
        this.lobby.addListController(this);
        this.model.addObserver(this.lobby);
        this.listener = new MessageGetter();
        this.listener.execute();
        return this.lobby;
    }

    @Override
    public void disposeOfView() {
        this.lobby.dispose();
        this.model = null;
        this.lobby = null;
//        if(playersListener != null) playersListener;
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
                serverSender.leaveLobby(model.lobbyName);
            } catch (ServerException e) {
                WindowSwitcher.showError(this.lobby, e);
                setChanged();
                notifyObservers(SwitchWindow.toMenu());
            }
        } else if (button == lobby.BottoneInizio) {
            if(!model.admin) {
                WindowSwitcher.showError(this.lobby, "Permesso Negato");
            }
            listener.stop();
            setChanged();
            notifyObservers(SwitchWindow.toGame());
        }
    }

    class MessageGetter extends SwingWorker<Message, Message> {
        boolean running = true;

        MessageGetter() {
        }
        @Override
        public Message doInBackground() {
            while (running) {
                Message message = null;
                try {
                    System.out.println("Getting");
                    message = server.serverListener.messages.take();
                    System.out.println("Gotten");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println("Got one Lobby Controller");
                if (message instanceof Request) {
                    handle((Request) message);
                } else if(message instanceof Success) {
                    handle((Success) message);
                } else if(message instanceof Failure) {
                    handle((Failure) message);
                }
            }
            return null;
        }

        protected void stop() {
            running = false;
        }
        protected void handle(Success success) {
            if(success instanceof SyncPlayersSuccess) {
                SwingUtilities.invokeLater(() -> model.update(((SyncPlayersSuccess) success).getPlayers()));
            }
        }

        protected void handle(Request request) {
            if(request instanceof LeaveRequest) {
                System.out.println("LobbyController has to go");
                SwingUtilities.invokeLater(() -> {
                    setChanged();
                    notifyObservers(SwitchWindow.toLobbyList());
                });
                stop();
            } else if(request instanceof InitializeFieldRequest) {
                System.out.println("LobbyController has to go");
                SwingUtilities.invokeLater(() -> {
                    setChanged();
                    notifyObservers(SwitchWindow.toGame((InitializeFieldRequest) request));
                });
                stop();
            }
        }

        protected void handle(Failure failure) {
            SwingUtilities.invokeLater(() -> WindowSwitcher.showError(lobby, failure.getMessage()));
        }

        protected void done() {
            super.done();
            System.out.println("PlayerListener says goodbye");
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