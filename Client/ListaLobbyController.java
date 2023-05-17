package Client;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.util.ArrayList;
import java.util.Observable;

public class ListaLobbyController extends Observable implements Controller, ActionListener {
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
        this.model.addObserver(this.listaLobby);
        connect();
        updateLobbies();
        return this.listaLobby;
    }

    private void updateLobbies() {
        SwingWorker worker = new SwingWorker() {
            @Override
            public Object doInBackground() throws Exception {
                ArrayList<String[]> lobbies = server.getLobbies();
                model.update(lobbies);
                return null;
            }

            @Override
            protected void done() {
                super.done();
                System.out.println("done");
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
        JButton clickedButton = (JButton) e.getSource();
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
}