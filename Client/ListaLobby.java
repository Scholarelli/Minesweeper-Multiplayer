package Client;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class ListaLobby extends JFrame implements Observer {
    private JList listaLobby;
    private JPanel panel1;
    protected JButton bottoneLobby, bottoneServer;
    protected JButton bottoneIndietro;
    protected JButton bottoneAggiorna;
    private JScrollPane scrollPane;

    public ListaLobby() {
        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(panel1);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        panel1.setBackground(new Color(154, 154, 154));
        listaLobby.setBackground(new Color(210, 210, 210));
        listaLobby.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        bottoneIndietro.setFocusPainted(false);
        bottoneLobby.setFocusPainted(false);
        bottoneServer.setFocusPainted(false);
        bottoneServer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottoneLobby.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottoneIndietro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pack();// setta le dimensioni in modo tale che ogni componente si ala suo interno


    }

    public void addController(ActionListener controller) {
        bottoneIndietro.addActionListener(controller);
        bottoneLobby.addActionListener(controller);
        bottoneServer.addActionListener(controller);
        bottoneAggiorna.addActionListener(controller);
    }

    public void addListController(MouseListener controller) {
        listaLobby.addMouseListener(controller);
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof ArrayList)) return;
        ArrayList<String[]> lobbies = (ArrayList<String[]>)  arg;
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String[] lobby : lobbies) {
            StringBuilder lobbyString = new StringBuilder(lobby[0]);
            if (!(lobby.length == 1 || lobby[1] == null))
                lobbyString.append(" [PASSWORD]");
            listModel.addElement(lobbyString.toString());
        }
        listaLobby.setModel(listModel);
    }
}