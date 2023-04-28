package MineSweeper;

import javax.swing.*;
import java.awt.*;

public class Lobby extends JFrame {
    private JList listaUtenti;
    private JPanel panel1;
    private JButton BottoneInizio;
    private JButton BottoneIndietro;


    public Lobby(){

        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(panel1);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        setVisible(true); // rende la finestra visibile
        panel1.setVisible(true);
        panel1.setBackground(new Color(154, 154, 154));
        listaUtenti.setBackground(new Color(210, 210, 210));
        listaUtenti.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        BottoneInizio.setFocusPainted(false);
        BottoneIndietro.setFocusPainted(false);

        BottoneIndietro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        BottoneInizio.setFont(new Font("Segoe UI", Font.BOLD, 14));

        listaUtenti.setFont(new Font("Segoe UI", Font.BOLD, 16));


        pack();// setta le dimensioni in modo tale che ogni componente si ala suo interno
    }
    public static void main(String[] args) {

        Lobby utenti= new Lobby();
    }



}
