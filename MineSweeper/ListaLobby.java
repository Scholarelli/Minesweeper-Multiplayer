package MineSweeper;

import javax.swing.*;
import java.awt.*;

public class ListaLobby extends JFrame {
    private JList listaLobby;
    private JPanel panel1;
    private JButton bottoneLobby;
    private JButton bottoneServer;
    private JButton bottoneIndietro;

    public ListaLobby() {
        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(panel1);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        setVisible(true); // rende la finestra visibile
        panel1.setVisible(true);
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

    public static void main(String[] args) {


        ListaLobby lobby = new ListaLobby();


    }

}


