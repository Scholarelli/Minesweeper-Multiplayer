package MineSweeper;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Gioco extends JFrame {


    private JPanel panel1;
    private Campominato CampodiGioco;


    Gioco() {
        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        setVisible(true); // rende la finestra visibile
        panel1 = new JPanel(new GridBagLayout());
        panel1.setFont(new Font("Segoe UI", Font.BOLD, 14));

        GridBagConstraints constraints = new GridBagConstraints(); // creiamo i constraints che usiamo per decidere in quale cella mettere i componenti
        constraints.gridy = 0;
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.weighty = 0;
        constraints.ipady= 10; // margine griglia jlabel

        panel1.add(new JLabel("Flags: 10"), constraints);
        constraints.gridy = 0;
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.weighty = 0;


        panel1.add(new JLabel("in corso"), constraints);
        constraints.gridy = 0;
        constraints.gridx = 2;
        constraints.weightx = 1;
        constraints.weighty = 0;

        panel1.add(new JLabel("Time: 0"), constraints);
        constraints.gridy = 1;
        constraints.gridx = 0;
        constraints.weighty = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.gridwidth = 3;
        constraints.ipady= 0;


        CampodiGioco = new Campominato(10, 10);
        panel1.add(CampodiGioco, constraints);
        panel1.setVisible(true);
        setContentPane(panel1);


         panel1.setBorder(new EmptyBorder(0,5,5,5)); // margini lateriali griglia


        pack();
    }


    public class Campominato extends JPanel {
        int larghezza;
        int lunghezza;
        int[][] CampoMinato;

        public Campominato(int largehzza, int lunghezza) { // costruttore
            super();
            larghezza = largehzza;
            lunghezza = lunghezza;
            CampoMinato = new int[lunghezza][largehzza]; // gli passo i parametri
            setLayout(new GridLayout(lunghezza, largehzza));
            for (int i = 0; i < largehzza; i++) {
                for (int j = 0; j < lunghezza; j++) {
                    add(new JButton("1"));
                }
            }
            setVisible(true);

        }


        Campominato() {
            super();
        }
    }


    public static void main(String[] args) {

        new Gioco();
    }


}
