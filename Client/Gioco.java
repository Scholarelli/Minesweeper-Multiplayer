package Client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;

public class Gioco extends JFrame implements Observer {


    private JPanel panel1;
    private CampoMinato gamePanel;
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


        gamePanel = new CampoMinato(x, y);
        panel1.add(gamePanel, constraints);
        setContentPane(panel1);

        panel1.setBorder(new EmptyBorder(0, 5, 5, 5)); // margini laterali griglia

    }

    Gioco() {
        this(10, 10);
    }


    public static class CampoMinato extends JPanel {
        int larghezza;
        int altezza;
        Cella[][] CampoMinato;

        public CampoMinato(int larghezza, int altezza) { // costruttore
            super();
            this.larghezza = larghezza;
            this.altezza = altezza;
            CampoMinato = new Cella[altezza][larghezza]; // gli passo i parametri
            setLayout(new GridLayout(altezza, larghezza));
            for (int i = 0; i < altezza; i++) {
                for (int j = 0; j < larghezza; j++) {
                    CampoMinato[i][j] = new Cella("x", j, i);
                    add(CampoMinato[i][j]);
                }
            }
            setVisible(true);
        }

        public CampoMinato(Gioco.CampoMinato x) {
            this.larghezza = x.larghezza;
            this.altezza = x.altezza;
            CampoMinato = new Cella[altezza][larghezza]; // gli passo i parametri
            setLayout(new GridLayout(altezza, larghezza));
            for (int i = 0; i < altezza; i++) {
                for (int j = 0; j < larghezza; j++) {
                    CampoMinato[i][j] = new Cella(x.getCella(j, i));
                    add(CampoMinato[i][j]);
                }
            }
            setVisible(true);
        }

        public ArrayList<Cella> getButtons() {
            ArrayList<Cella> celle = new ArrayList<>(larghezza * altezza);
            for (int i = 0; i < altezza; i++) {
                for (int j = 0; j < larghezza; j++) {
                    celle.add(CampoMinato[i][j]);
                }
            }
            return celle;
        }

        public Cella getCella(int x, int y) {
            return CampoMinato[y][x];
        }

        public void updateCella(int x, int y, String valore) {
            Cella cella = CampoMinato[y][x];
            cella.setText(valore);
            switch (valore) {
                case "B":
                    cella.setForeground(Color.GREEN);
                    break;
                case "-1":
                    cella.setForeground(Color.RED);
                    break;
                case "1":
                    cella.setForeground(Color.BLACK);
                    break;
                case "2":
                    cella.setForeground(new Color(66, 135, 245)); // LIGHT BLUE
                    break;
                case "3":
                    cella.setForeground(new Color(150, 98, 24));
                    break;
                case "4":
                    cella.setForeground(Color.BLUE);
                    break;
                case "5":
                    cella.setForeground(new Color(126, 0, 2));
                    break;
                case "6":
                    cella.setForeground(new Color(8, 122, 135));
                    break;
                case "7":
                    cella.setForeground(Color.GRAY);
                    break;
                case "8":
                    cella.setForeground(new Color(97, 6, 153));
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

        CampoMinato() {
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
        CampoMinato nuovoCampodiGioco = new CampoMinato(gamePanel);
        for (Cella cella : celle) {
            nuovoCampodiGioco.updateCella(cella.x, cella.y, cella.getTestuale());
        }
        gamePanel = nuovoCampodiGioco;
    }

    public void addMouseListenerButtons(MouseListener actionListener) {
        for (CampoMinato.Cella button : gamePanel.getButtons()) {
            button.addMouseListener(actionListener);
        }
    }

    public void removeMouseListenerButtons(MouseListener actionListener) {
        for (CampoMinato.Cella button : gamePanel.getButtons()) {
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