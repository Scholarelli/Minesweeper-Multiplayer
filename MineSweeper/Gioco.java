package MineSweeper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseListener;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class Gioco extends JFrame implements Observer {


    private JPanel panel1;
    private Campominato CampodiGioco;


    Gioco(int x, int y) {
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
        constraints.ipady = 10; // margine griglia jlabel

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
        constraints.ipady = 0;


        CampodiGioco = new Campominato(x, y);
        panel1.add(CampodiGioco, constraints);
        panel1.setVisible(true);
        setContentPane(panel1);


        panel1.setBorder(new EmptyBorder(0, 5, 5, 5)); // margini lateriali griglia


        pack();
    }

    Gioco() {
        this(10, 10);
    }


    public class Campominato extends JPanel {
        int larghezza;
        int lunghezza;
        Cella[][] CampoMinato;

        public Campominato(int larghezza, int lunghezza) { // costruttore
            super();
            this.larghezza = larghezza;
            this.lunghezza = lunghezza;
            CampoMinato = new Cella[lunghezza][larghezza]; // gli passo i parametri
            setLayout(new GridLayout(lunghezza, larghezza));
            for (int i = 0; i < larghezza; i++) {
                for (int j = 0; j < lunghezza; j++) {
                    CampoMinato[j][i] = new Cella("x", j, i);
                    add(CampoMinato[j][i]);
                }
            }
            setVisible(true);

        }

        public ArrayList<Cella> getButtons() {
            ArrayList<Cella> celle = new ArrayList<>(larghezza * lunghezza);
            for (int i = 0; i < larghezza; i++) {
                for (int j = 0; j < lunghezza; j++) {
                    celle.add(CampoMinato[i][j]);
                }
            }
            return celle;
        }

        class Cella extends JButton {

            int x;
            int y;

            Cella(String text, int x, int y) {
                super(text);
                this.x = x;
                this.y = y;
            }

        }

        Campominato() {
            super();
        }

    }

    public void addMouseListenerButtons(MouseListener actionListener) {
        for (Campominato.Cella button : CampodiGioco.getButtons()) {
            button.addMouseListener(actionListener);
        }
    }

    public void removeMouseListenerButtons(MouseListener actionListener) {
        for (Campominato.Cella button : CampodiGioco.getButtons()) {
            button.removeMouseListener(actionListener);
        }
    }

    @Override
    public void update(Observable o, Object arg) {
        boolean perso = false;
        ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
        for (Cella cella : changedList) {
            if (cella.getValue() == -1) perso = true;
            int x = cella.x;
            int y = cella.y;
            CampodiGioco.CampoMinato[x][y].setText(cella.getTestuale());
        }

        if (perso) {
            JOptionPane.showMessageDialog(this, "HAI PERSO");
        }
    }

    public void updateCella(int x, int y, String valore) {
        CampodiGioco.CampoMinato[x][y].setText(valore);
    }

    public static void main(String[] args) {

        new Gioco();
    }
}