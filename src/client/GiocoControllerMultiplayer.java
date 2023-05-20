package client;

import request.Message;
import request.MessageFactory;
import request.UpdateCellsRequest;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class GiocoControllerMultiplayer {
//public class GiocoControllerMultiplayer extends GiocoController implements Observer {
//    ServerCommunicator server;
//    UpdateListener updateListener;
//    ArrayList<String> turns = new ArrayList<>();
//    int current = 0;
//    GiocoControllerMultiplayer(ServerCommunicator server) {
//        super();
//        this.server = server;
//    }
//
//    GiocoControllerMultiplayer(Campo campo, ServerCommunicator server) {
//        super(campo);
//        this.server = server;
//    }
//
//    public GiocoControllerMultiplayer(Campo campo, Gioco gioco, ServerCommunicator server) {
//        super(campo, gioco);
//        this.server = server;
//    }
//
//
//    @Override
//    public JFrame getNewView() {
//        campo.addObserver(this);
//        if(server.getInitializeFieldRequest() == null) server.initializePlayers(campo.field, campo.getBombsNum());
//        if (server.getInitializeFieldRequest() != null) this.turns = server.getInitializeFieldRequest().players;
////        else this.turns = server.getTurns();
//        this.updateListener = new UpdateListener();
//        this.updateListener.execute();
//        return super.getNewView();
//    }
//
//    @Override
//    public void disposeOfView() {
//        this.updateListener.cancel(true);
//        this.updateListener = null;
//        campo.deleteObserver(this);
//        super.disposeOfView();
//    }
//
//    @Override
//    public void mousePressed(MouseEvent e) {
////        if (!server.username.equals(turns.get(current))) return;
//        Gioco.CampoMinato.Cella bottone = (Gioco.CampoMinato.Cella) e.getSource();
//        int x = bottone.x;
//        int y = bottone.y;
//        StatoCella statoCella = campo.getStato(x, y);
//        if (SwingUtilities.isLeftMouseButton(e)) {
//            if (statoCella == StatoCella.Coperta) {
//                campo.rivelaAdiacenti(x, y);
//                campo.notifyObservers();
//            } else if (statoCella == StatoCella.Bandiera) {
//                campo.toggleBandiera(x, y);
//                campo.notifyObservers();
//                gioco.updateFlagsCounter(campo.getBombsCounter());
//            }
//        } else if (SwingUtilities.isRightMouseButton(e)) {
//            if (statoCella != StatoCella.Scoperta) {
//                campo.toggleBandiera(x, y);
//                campo.notifyObservers();
//                gioco.updateFlagsCounter(campo.getBombsCounter());
//            }
//        }
//    }
//
//    @Override
//    public void update(Observable o, Object arg) {
//        if (!(arg instanceof ArrayList)) return;
//        ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
//        if (o instanceof Campo) server.syncPlayers(changedList);
//    }
//
//    public void changeCells(ArrayList<Cella> cells) {
//        campo.deleteObserver(this);
//        for (Cella cella : cells) {
//            switch (cella.statoCella) {
//                case Bandiera:
//                    campo.toggleBandiera(cella);
//                    campo.notifyObservers();
//                case Coperta:
//                    campo.toggleBandiera(cella);
//                    campo.notifyObservers();
//                    gioco.updateFlagsCounter(campo.getBombsCounter());
//                case Scoperta:
//                    campo.rivelaAdiacenti(cella);
//                    campo.notifyObservers();
//                    gioco.updateFlagsCounter(campo.getBombsCounter());
//            }
//        }
//        campo.addObserver(this);
//    }
//
//    class UpdateListener extends SwingWorker {
//
//        @Override
//        protected Object doInBackground() throws Exception {
//            while (true) {
//                String serverMessage = server.getMessageAsync();
//                if (serverMessage == null) continue;
//                System.out.println(serverMessage);
//                Message message = MessageFactory.getMessage(serverMessage);
//                if (message instanceof UpdateCellsRequest) {
//                    ArrayList<Cella> cells = ServerCommunicator.deserializeCells(((UpdateCellsRequest) message).getCells());
//                    changeCells(cells);
//                }
//            }
//        }
//    }
}