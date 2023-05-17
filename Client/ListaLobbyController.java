package Client;

import request.Result;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.util.ArrayList;
import java.util.Observable;

public class ListaLobbyController extends Observable implements Controller, ActionListener, MouseListener {
    ListaLobby listaLobby;
    ListaLobbyModel model;
    ServerCommunicator server;

    ListaLobbyController(ServerCommunicator server) {
        this.server = server;
    }

    public void connect() {
        try {
            if (!server.isConnected()) server.connect();
        } catch (ClosedChannelException e) {
            JOptionPane.showMessageDialog(null, "Server specificato non esiste");
            e.printStackTrace();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Impossibile connettersi al server");
            e.printStackTrace();
        }
    }

    public void connect(String address, int port) {
        try {
            server.changeIP(address, port);
            connect();
        } catch (ClosedChannelException e) {
            JOptionPane.showMessageDialog(null, "Server specificato non esiste");
            e.printStackTrace();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Impossibile connettersi al server");
            e.printStackTrace();
        }
    }

    @Override
    public JFrame getNewView() {
        this.listaLobby = new ListaLobby();
        this.model = new ListaLobbyModel();
        this.listaLobby.addController(this);
        this.listaLobby.addListController(this);
        this.model.addObserver(this.listaLobby);
        connect();
        updateLobbies();
        return this.listaLobby;
    }

    private void updateLobbies() {
        SwingWorker worker = new SwingWorker() {
            ArrayList<String[]> lobbies;
            @Override
            public Object doInBackground() throws Exception {
                lobbies = server.getLobbies();
                return null;
            }

            @Override
            protected void done() {
                super.done();
                model.update(lobbies);
            }
        };
        worker.execute();
    }

    @Override
    public void disposeOfView() {
        this.listaLobby.dispose();
        this.listaLobby = null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            handleButton((JButton) e.getSource());
        }
    }

    public void handleButton(JButton clickedButton) {
        setChanged();
        if (clickedButton == listaLobby.bottoneIndietro) {
            notifyObservers(Window.Menu);
        } else if (clickedButton == listaLobby.bottoneAggiorna) {
            updateLobbies();
        } else if (clickedButton == listaLobby.bottoneLobby) {
            String nome = JOptionPane.showInputDialog(this.listaLobby, "Scegli nome lobby");
            String password = JOptionPane.showInputDialog(this.listaLobby, "Scegli password lobby(ESC per nessuna)");
            if (nome == null) return;
            server.createLobby(nome, password);
            updateLobbies();
        } else if (clickedButton == listaLobby.bottoneServer) {
            String indirizzo = JOptionPane.showInputDialog(this.listaLobby, "Inserisci indirizzo ip");
            if (indirizzo == null) return;
            int porta = -1;
            if (indirizzo.contains(":")) {
                String tokens[] = indirizzo.split(":");
                indirizzo = tokens[0];
                try {
                    porta = Integer.parseInt(tokens[1]);
                } catch (Exception exception) {

                }
            }
            while (porta < 0 || porta > 65535) {
                try {
                    String input = JOptionPane.showInputDialog(this.listaLobby, "Inserisci porta");
                    porta = Integer.parseInt(input);
                    if (porta < 0 || porta > 65535)
                        JOptionPane.showMessageDialog(this.listaLobby, "Inserisci una porta corretta!");
                } catch (NumberFormatException exception) {
                    JOptionPane.showMessageDialog(this.listaLobby, "Inserisci una porta corretta!");
                    continue;
                }
                break;
            }
            connect(indirizzo, porta);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        JList jList = (JList) e.getSource();
        if(jList.getSelectedValue() == null) return;
        int userAnswer = JOptionPane.showConfirmDialog(this.listaLobby, String.format("Vuoi veramente unirti a %s?", jList.getSelectedValue()));
        if (userAnswer != 0) return; // Se l'utente non ha premuto Sì

        Result result = server.joinLobby((String) jList.getSelectedValue());
        if (!result.isSuccess()) {
            JOptionPane.showMessageDialog(this.listaLobby, result.message);
            return;
        }
        setChanged();
        notifyObservers(Window.Lobby);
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