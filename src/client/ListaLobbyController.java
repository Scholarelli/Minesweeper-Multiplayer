package client;

import request.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.net.InetSocketAddress;
import java.util.Observable;
import java.util.concurrent.atomic.AtomicBoolean;

public class ListaLobbyController extends Observable implements Controller, ActionListener, MouseListener {
    ListaLobbyView listaLobbyView;
    ListaLobbyModel model;
    ServerSender serverSender;
    MessageGetter listener;
    ServerConnection server;

    ListaLobbyController(ServerSender server, ServerConnection serverConnection) {
        this.serverSender = server;
        this.server = serverConnection;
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
        this.listaLobbyView = new ListaLobbyView();
        this.model = new ListaLobbyModel();
        this.listaLobbyView.addController(this);
        this.listaLobbyView.addListController(this);
        this.model.addObserver(this.listaLobbyView);
        if (!server.isConnected()) {
            InetSocketAddress socketAddress = addressInput();
            if (socketAddress == null) return null;
            try {
                connect(socketAddress);
            } catch (ServerException e) {
                System.err.println(e.getMessage());
                SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
                return null;
            }
        }
        listener = new MessageGetter();
        listener.execute();
        try {
            serverSender.getLobbies();
        } catch (ServerException e) {
            System.err.println(e.getMessage());
        }
        return this.listaLobbyView;
    }

    @Override
    public void disposeOfView() {
        this.listaLobbyView.dispose();
        this.listaLobbyView = null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            handleButton((JButton) e.getSource());
        }
    }

    public void handleButton(JButton clickedButton) {
        setChanged();
        if (clickedButton == listaLobbyView.bottoneIndietro) {
            try {
                server.disconnect();
            } catch (ServerException e) {
                SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
            }
            notifyObservers(SwitchWindow.toMenu());
        } else if (clickedButton == listaLobbyView.bottoneAggiorna) {
            try {
                if (!server.isConnected()) {
                    server.connect();
                }
                serverSender.getLobbies();
            } catch (ServerException e) {
                SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
            }
        } else if (clickedButton == listaLobbyView.bottoneLobby) {
            if (!server.isConnected()) {
                JOptionPane.showMessageDialog(this.listaLobbyView, "Non connesso ad alcun server");
                return;
            }
            String nome = JOptionPane.showInputDialog(this.listaLobbyView, "Scegli nome lobby");
            if (nome == null) return;
            String password = JOptionPane.showInputDialog(this.listaLobbyView, "Scegli password lobby(ESC per nessuna)");
            try {
                serverSender.createLobby(nome, password);
            } catch (ServerException e) {
                SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
            }
        } else if (clickedButton == listaLobbyView.bottoneServer) {
            InetSocketAddress socketAddress = addressInput();
            if (socketAddress == null) return;
            try {
                connect(socketAddress);
            } catch (ServerException e) {
                SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
            }
        }
    }

    private void createLobby() {

    }

    // Per il JList
    @Override
    public void mouseClicked(MouseEvent e) {
        JList<String> jList = (JList<String>) e.getSource();
        if (jList.getSelectedValue() == null) return;
        joinLobby(jList.getSelectedIndex(), (String) jList.getSelectedValue());
    }

    private void joinLobby(int index, String name) {
        int userAnswer = JOptionPane.showConfirmDialog(this.listaLobbyView, String.format("Vuoi veramente unirti a %s?", name));
        if (userAnswer != 0) return; // Se l'utente non ha premuto Sì
        joinLobby(model.getLobbyName(index), null);
    }

    private void joinLobby(String name, String password) {
        try {
            serverSender.joinLobby(name, password);
        } catch (ServerException e) {
            SwingUtilities.invokeLater(() -> WindowSwitcher.showError(this.listaLobbyView, e));
        }
    }


    public InetSocketAddress addressInput() {
        String indirizzo = JOptionPane.showInputDialog(this.listaLobbyView, "Inserisci indirizzo IP", "51.75.206.159:8888");
        if (indirizzo == null || indirizzo.isEmpty()) return null;
        int porta = -1;
        String[] tokens = indirizzo.split(":");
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
                String input = JOptionPane.showInputDialog(this.listaLobbyView, "Inserisci porta");
                if (input == null) return null;
                porta = Integer.parseInt(input);
                if (porta < 0 || porta > 65535)
                    JOptionPane.showMessageDialog(this.listaLobbyView, "Inserisci una porta corretta!");
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this.listaLobbyView, "Inserisci una porta corretta!");
                continue;
            }
            break;
        }
        return new InetSocketAddress(indirizzo, porta);
    }


    class MessageGetter extends SwingWorker<Message, Message> {
        boolean running = true;

        MessageGetter() {
        }

        @Override
        protected Message doInBackground() {
            while (running) {
                Message message;
                try {
                    System.out.println("Hey I'm still here!");
                    message = server.serverListener.messages.take();
                    if (message instanceof Request) {
                        handle((Request) message);
                    } else if (message instanceof Success) {
                        handle((Success) message);
                    } else if (message instanceof Failure) {
                        handle((Failure) message);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        protected void handle(Request message) {
        }

        protected void handle(Success success) {
            if (success instanceof GetLobbySuccess) {
                updateLobbies((GetLobbySuccess) success);
            } else if (success instanceof CreateSuccess) {
                System.out.println("YASSS");
                CreateSuccess createSuccess = (CreateSuccess) success;
                SwingUtilities.invokeLater(() -> joinLobby(createSuccess.name, createSuccess.password));
            } else if (success instanceof JoinSuccess) {
                System.out.println("Time to go");
                SwingUtilities.invokeLater(() -> {
                    setChanged();
                    notifyObservers(SwitchWindow.toLobby((JoinSuccess) success));
                });
                stop();
            }
        }

        protected void handle(Failure failure) {
            SwingUtilities.invokeLater(() -> WindowSwitcher.showError(listaLobbyView, failure.getMessage()));
        }


        protected void updateLobbies(GetLobbySuccess getLobby) {
            SwingUtilities.invokeLater(() -> model.update(getLobby.getLobbies()));
        }

        public void stop() {
            running = false;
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