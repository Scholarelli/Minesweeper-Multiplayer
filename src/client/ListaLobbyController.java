package client;

import request.Failure;
import request.Message;
import request.Result;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.net.InetSocketAddress;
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

    public void connect(InetSocketAddress socketAddress) throws ServerException {
        server.changeIP(socketAddress);
        server.connect();
    }

    public void connect(String indirizzo, int porta) throws ServerException {
        connect(new InetSocketAddress(indirizzo, porta));
    }

    @Override
    public JFrame getNewView() {
        this.listaLobby = new ListaLobby();
        this.model = new ListaLobbyModel();
        this.listaLobby.addController(this);
        this.listaLobby.addListController(this);
        this.model.addObserver(this.listaLobby);
        InetSocketAddress socketAddress = null;
        socketAddress = addressInput();
        if (socketAddress == null) return null;
        try {
            connect(socketAddress);
            updateLobbies();
            return this.listaLobby;
        } catch (ServerException e) {
            System.err.println(e.getMessage());
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, e.getMessage()));
            return null;
        }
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
                if (lobbies != null) model.update(lobbies);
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
            try {
                server.leaveLobby();
            } catch (ServerException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, e.getMessage()));
            }
            notifyObservers(Window.Menu);
        } else if (clickedButton == listaLobby.bottoneAggiorna) {
            try {
                if (!server.isConnected()) {
                    server.connect();
                }
                updateLobbies();
            } catch (ServerException e) {
                JOptionPane.showMessageDialog(this.listaLobby, e.getMessage());
            }
        } else if (clickedButton == listaLobby.bottoneLobby) {
            if (!server.isConnected()) {
                JOptionPane.showMessageDialog(this.listaLobby, "Non connesso ad alcun server");
                return;
            }
            String nome = JOptionPane.showInputDialog(this.listaLobby, "Scegli nome lobby");
            if (nome == null) return;
            String password = JOptionPane.showInputDialog(this.listaLobby, "Scegli password lobby(ESC per nessuna)");
            try {
                Message message = server.createLobby(nome, password);
                if (message instanceof Failure) {
                    JOptionPane.showMessageDialog(this.listaLobby, ((Failure) message).message);return;
                }
            } catch (ServerException e) {
                JOptionPane.showMessageDialog(this.listaLobby, e.getMessage());
                return;
            }
            try {
                updateLobbies();
                server.joinLobby(nome, password);
                server.admin = true;
                setChanged();
                notifyObservers(Window.Lobby);
            } catch (ServerException e) {
                JOptionPane.showMessageDialog(this.listaLobby, e.getMessage());
            }
        } else if (clickedButton == listaLobby.bottoneServer) {
            InetSocketAddress socketAddress = addressInput();
            if (socketAddress == null) return;
            try {
                connect(socketAddress);
            } catch (ServerException e) {
                JOptionPane.showMessageDialog(this.listaLobby, e.getMessage());
            }
        }
    }

    private void createLobby() {

    }

    // Per il JList
    @Override
    public void mouseClicked(MouseEvent e) {
        JList jList = (JList) e.getSource();
        if (jList.getSelectedValue() == null) return;
        joinLobby(jList.getSelectedIndex(), (String) jList.getSelectedValue());
    }

    private void joinLobby(int index, String name) {
        int userAnswer = JOptionPane.showConfirmDialog(this.listaLobby, String.format("Vuoi veramente unirti a %s?", name));
        if (userAnswer != 0) return; // Se l'utente non ha premuto Sì
        try {
            Result result = server.joinLobby(model.getLobbyName(index));
            setChanged();
            notifyObservers(Window.Lobby);
        } catch (ServerException e) {
            JOptionPane.showMessageDialog(this.listaLobby, e.getMessage());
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

    public InetSocketAddress addressInput() {
        String indirizzo = JOptionPane.showInputDialog(this.listaLobby, "Inserisci indirizzo IP", "51.75.206.159:8888");
        if (indirizzo == null || indirizzo.isEmpty()) return null;
        int porta = -1;
        String tokens[] = indirizzo.split(":");
        indirizzo = tokens[0];
        try {
            porta = Integer.parseInt(tokens[1]);
            return new InetSocketAddress(indirizzo, porta);
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            return new InetSocketAddress(indirizzo, 8888);
        } catch (NumberFormatException e) {
            System.err.println("Porta incorretta, proseguiamo");
        }
        while (porta < 0 || porta > 65535) {
            try {
                String input = JOptionPane.showInputDialog(this.listaLobby, "Inserisci porta");
                if (input == null) return null;
                porta = Integer.parseInt(input);
                if (porta < 0 || porta > 65535)
                    JOptionPane.showMessageDialog(this.listaLobby, "Inserisci una porta corretta!");
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this.listaLobby, "Inserisci una porta corretta!");
                continue;
            }
            break;
        }
        return new InetSocketAddress(indirizzo, porta);
    }

    public static void main(String[] args) {
        String ciao = "cia";
        String ciuz = "cia";
        ciao += "b";
                ciuz += "b";
        System.out.println(ciuz == ciao);
    }
}