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
        setContentPane(panel1); // imposta il contenuto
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
        bottoneAggiorna.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pack();


    }

    public void addController(ActionListener controller) {
        bottoneIndietro.addActionListener(controller); // qunado viene cliccato farà qualcosa
        bottoneLobby.addActionListener(controller);
        bottoneServer.addActionListener(controller);
        bottoneAggiorna.addActionListener(controller);
    }

    public void addListController(MouseListener controller) {
        listaLobby.addMouseListener(controller);
    }


    //metodo update= riceve aggiornamenti e aggiorna
    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof ArrayList)) return; //verifica se l'argomento arg è effettivamente un'istanza di ArrayList
        ArrayList<String[]> lobbies = (ArrayList<String[]>)  arg; // casting
        DefaultListModel<String> listModel = new DefaultListModel<>(); //classe utilizzata per memorizzare gli elementi di una lista

        for (String[] lobby : lobbies) {
            StringBuilder lobbyString = new StringBuilder(lobby[0]);//oggetto stingbuilder
            if (!(lobby.length == 1 || lobby[1] == null))
                lobbyString.append(" [PASSWORD]");
            listModel.addElement(lobbyString.toString()); //lobbyString viene convertita in una stringa finale e aggiunta all'oggetto listModel
        }
        listaLobby.setModel(listModel);//nuovo set di elementi della lista.
    }
}