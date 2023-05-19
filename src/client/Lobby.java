package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class Lobby extends JFrame implements Observer {
    public JList listaUtenti;
    private JPanel panel1;
    public JButton BottoneInizio;
    public JButton BottoneIndietro;


    public Lobby(){

        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(panel1);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        panel1.setBackground(new Color(154, 154, 154));
        listaUtenti.setBackground(new Color(210, 210, 210));
        listaUtenti.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        BottoneInizio.setFocusPainted(false);
        BottoneIndietro.setFocusPainted(false);

        BottoneIndietro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        BottoneInizio.setFont(new Font("Segoe UI", Font.BOLD, 14));

        listaUtenti.setFont(new Font("Segoe UI", Font.BOLD, 16));


        pack();
    }

    public void addController(ActionListener controller) {
        BottoneInizio.addActionListener(controller);//quando viene  cliccato farà qualcosa
        BottoneIndietro.addActionListener(controller);
    }


    //MouseListener= un'interfaccia che definisce metodi per la gestione degli eventi generati da un componente
    public void addListController(MouseListener controller) {
        listaUtenti.addMouseListener(controller);
    }



    //metodo update= riceve aggiornamenti e aggiorna
    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof ArrayList)) return;
        ArrayList<String[]> players = (ArrayList<String[]>) arg;
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String[] player : players) {
            StringBuilder playerString = new StringBuilder(player[0]);
            if (!(player.length == 2 || player[2] == null))
                playerString.append(" [ADMIN]");
            System.out.println(playerString);
            listModel.addElement(playerString.toString());
        }
        listaUtenti.setModel(listModel);
    }
}