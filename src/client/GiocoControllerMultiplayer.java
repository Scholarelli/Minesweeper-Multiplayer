package client;

import request.*;
import server.Player;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class GiocoControllerMultiplayer extends GiocoController implements Observer {
    GiocoMultiPlayerModel model;
    ServerConnection server;
    ServerSender serverSender;
    MessageGetter listener;


    public GiocoControllerMultiplayer(Campo campo, ServerSender serverSender, ServerConnection server) {
        super(campo);
        this.serverSender = serverSender;
        this.server = server;
    }

    public void initialize(InitializeFieldRequest initializeFieldRequest, LobbyModel model) {
        this.model = new GiocoMultiPlayerModel();
        this.model.username = model.username;
        this.model.lobbyName = model.lobbyName;
        this.model.players = model.players;
        try {
            if (initializeFieldRequest == null) {
                serverSender.initializePlayers(campo.field, campo.getBombsNum(), model.lobbyName);
            } else {
                campo.crea(initializeFieldRequest);
            }
        } catch (ServerException e) {
            WindowSwitcher.showError(this.giocoView, e.getMessage());
        }
    }

    @Override
    public GiocoView getNewView() {
        campo.addObserver(this);
        this.listener = new MessageGetter();
        this.listener.execute();
        this.giocoView = new GiocoView(campo.getColumns(), campo.getRows(), true);
        campo.addObserver(giocoView);
        giocoView.updateFlagsCounter(campo.getBombsCounter());
        this.giocoView.addMouseListenerButtons(this);
        this.model.addObserver(giocoView);
        this.model.setPlayers(this.model.players); // Lo faccio per triggerare il notifyobservers()
        return giocoView;
    }

    @Override
    public void disposeOfView() {
        campo.deleteObserver(this);
        super.disposeOfView();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if(!model.isClientTurn()) return;
        GiocoView.CampoMinato.Cella bottone = (GiocoView.CampoMinato.Cella) e.getSource();
        int x = bottone.x;
        int y = bottone.y;
        StatoCella statoCella = campo.getStato(x, y);
        if (SwingUtilities.isLeftMouseButton(e)) {
            if (statoCella == StatoCella.Coperta) {
                campo.rivelaAdiacenti(x, y);
                campo.notifyObservers();
                model.nextTurn();
            } else if (statoCella == StatoCella.Bandiera) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
                giocoView.updateFlagsCounter(campo.getBombsCounter());
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            if (statoCella != StatoCella.Scoperta) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
                giocoView.updateFlagsCounter(campo.getBombsCounter());
            }
        }
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof ArrayList)) return;
        ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
        try {
            if (o instanceof Campo) {
                serverSender.syncPlayers(changedList, model.lobbyName);
            }
            if(model.isClientTurn())
                SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this.giocoView, "E' il tuo turno"));
        } catch (ServerException e) {
            WindowSwitcher.showError(this.giocoView, e.getMessage());
        }
    }

    public void changeCells(ArrayList<Cella> cells) {
        campo.deleteObserver(this);
        boolean nextTurn = false;
        for (Cella cella : cells) {
            switch (cella.statoCella) {
                case Bandiera:
                    campo.toggleBandiera(cella);
                    campo.notifyObservers();
                    break;
                case Coperta:
                    campo.toggleBandiera(cella);
                    campo.notifyObservers();
                    giocoView.updateFlagsCounter(campo.getBombsCounter());
                    break;
                case Scoperta:
                    campo.rivelaAdiacenti(cella);
                    campo.notifyObservers();
                    nextTurn = true;
                    giocoView.updateFlagsCounter(campo.getBombsCounter());
                    break;
            }
        }
        if(nextTurn) model.nextTurn();
        campo.addObserver(this);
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
                System.out.println("Got one GiocoController");
                if (message instanceof Request) {
                    handle((Request) message);
                } else if (message instanceof Success) {
                    handle((Success) message);
                } else if (message instanceof Failure) {
                    handle((Failure) message);
                }
            }
            return null;
        }

        protected void stop() {
            running = false;
        }

        protected void handle(Success success) {
            if (success instanceof SyncPlayersSuccess) {
                SwingUtilities.invokeLater(() -> model.setPlayers(((SyncPlayersSuccess) success).getPlayers()));
            }
        }

        protected void handle(Request request) {
            if (request instanceof LeaveRequest) {
                System.out.println("LobbyController has to go");
//                SwingUtilities.invokeLater(() -> {
//                    setChanged();
//                    notifyObservers(SwitchWindow.toLobbyList());
//                });
                stop();
            } else if(request instanceof UpdateCellsRequest) {
                changeCells(((UpdateCellsRequest) request).getCells());
            }
        }

        protected void handle(Failure failure) {
            SwingUtilities.invokeLater(() -> WindowSwitcher.showError(giocoView, failure.getMessage()));
        }

        protected void done() {
            super.done();
            System.out.println("PlayerListener says goodbye");
        }
    }
}