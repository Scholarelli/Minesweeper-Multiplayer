package MineSweeper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class Gioco extends JFrame implements Observer {


    private JPanel panel1;
    private Campominato gamePanel;
    private JLabel timerLabel;
    private JLabel statusPartita;
    private JLabel contatoreFlag;
    int timer = 0;


    Gioco(int x, int y) {
       setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        panel1 = new JPanel(new GridBagLayout());
        panel1.setFont(new Font("Segoe UI", Font.BOLD, 14));

        GridBagConstraints constraints = new GridBagConstraints(); // creiamo i constraints che usiamo per decidere in quale cella mettere i componenti
        constraints.gridy = 0;
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.weighty = 0;
        constraints.ipady = 10; // margine griglia jlabel

        contatoreFlag = new JLabel("Flags:");
        panel1.add(contatoreFlag, constraints);
        constraints.gridy = 0;
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.weighty = 0;


        statusPartita = new JLabel("In corso");
        panel1.add(statusPartita, constraints);
        constraints.gridy = 0;
        constraints.gridx = 2;
        constraints.weightx = 1;
        constraints.weighty = 0;

        timerLabel = new JLabel("Time: 0");
        new Timer(1000, (e) -> {
            timer++;
            timerLabel.setText(String.format("Time: %d", timer));
        }).start();
        panel1.add(timerLabel, constraints);
        constraints.gridy = 1;
        constraints.gridx = 0;
        constraints.weighty = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.gridwidth = 3;
        constraints.ipady = 0;


        gamePanel = new Campominato(x, y);
        gamePanel.setBackground(Color.BLACK);
        panel1.add(gamePanel, constraints);
        setContentPane(panel1);

        panel1.setBorder(new EmptyBorder(0, 5, 5, 5)); // margini laterali griglia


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

        public Campominato(Campominato x) {
            this.larghezza = x.larghezza;
            this.lunghezza = x.lunghezza;
            CampoMinato = new Cella[lunghezza][larghezza]; // gli passo i parametri
            setLayout(new GridLayout(lunghezza, larghezza));
            for (int i = 0; i < larghezza; i++) {
                for (int j = 0; j < lunghezza; j++) {
                    CampoMinato[j][i] = new Cella(x.getCella(j, i));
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

        public Cella getCella(int x, int y) {
            return CampoMinato[x][y];
        }

        public void updateCella(int x, int y, String valore) {
            Cella cella = CampoMinato[x][y];
            cella.setText(valore);
            switch (valore) {
                case "B":
                    cella.setForeground(Color.GREEN);
                    break;
                case "-1":
                    cella.setForeground(Color.RED);
                    break;
                default:
                    cella.setForeground(Color.BLACK);
                    break;
            }

        }

        class Cella extends JButton{

            int x;
            int y;

            Cella(String text, int x, int y) {
                super(text);
                this.x = x;
                this.y = y;
            }

            Cella(Cella x) {
                super(x.getText());
                this.x = x.x;
                this.y = x.y;
            }
        }

        Campominato() {
            super();
        }

    }

    @Override
    public void update(Observable o, Object arg) {
        gamePanel.setVisible(false); // Evitiamo che Java Swing aggiorni il pannello mentre aggiorniamo i bottoni
        if (!(arg instanceof ArrayList)) return;
        ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
        for (Cella cella : changedList) {
            gamePanel.updateCella(cella.x, cella.y, cella.getTestuale());
        }
        gamePanel.setVisible(true);
    }

    private void updateCelle(ArrayList<Cella> celle) {
        Campominato nuovoCampodiGioco = new Campominato(gamePanel);
        for (Cella cella : celle) {
            nuovoCampodiGioco.updateCella(cella.x, cella.y, cella.getTestuale());
        }
        gamePanel = nuovoCampodiGioco;
    }

    public void addMouseListenerButtons(MouseListener actionListener) {
        for (Campominato.Cella button : gamePanel.getButtons()) {
            button.addMouseListener(actionListener);
        }
    }

    public void removeMouseListenerButtons(MouseListener actionListener) {
        for (Campominato.Cella button : gamePanel.getButtons()) {
            button.removeMouseListener(actionListener);
        }
    }


    public void updateFlagsCounter(int flags) {
        contatoreFlag.setText(String.format("Flags: %d", flags));
    }

    public static void main(String[] args) {

        new Gioco();
    }
}