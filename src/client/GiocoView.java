package client;

import com.sun.org.apache.xalan.internal.xsltc.compiler.util.StringStack;
import server.Player;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class GiocoView extends JFrame implements Observer {

    //oggetto = attributi e metodi
    //jlable= testo non modificabile
    private JPanel panel1;
    private CampoMinato gamePanel;
    private JLabel timerLabel;
    private JLabel statusPartita;
    private JLabel contatoreFlag;
    private JList turni;
    int timer = 0;


    GiocoView(int x, int y, boolean multiplayer) {
       setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // quando si chiude,si chiude il programma

        panel1 = new JPanel(new GridBagLayout());//oggetto jpanel utilizzando costruttore con argomento gridbaglayout


        panel1.setFont(new Font("Segoe UI", Font.BOLD, 14));

        //GridBagLayout=permette di posizionare i componenti all'interno di un pannello utilizzando un sistema di griglia
        GridBagConstraints constraints = new GridBagConstraints(); // creiamo i constraints che usiamo per decidere in quale cella mettere i componenti
        constraints.gridy = 0;
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.weighty = 0;
        constraints.ipady = 10; // margine griglia jlabel

       //jlable aggiunte al panel1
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

        //crea un nuovo oggetto Timer con intervallo da 1000 ms
        new Timer(1000, (e) -> {
            timer++; //ogni 1000ms incrementa
            timerLabel.setText(String.format("Time: %d", timer));// Aggiorna il testo del timerLabel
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

        if(multiplayer) {
            constraints.gridy = 1;
            constraints.gridx = 4;
            constraints.gridwidth = 1;
            constraints.weighty = 0;
            constraints.weightx = 1.0;
            constraints.fill = GridBagConstraints.BOTH;
            turni = new JList<String>(new String[]{});
            panel1.add(new JScrollPane(turni), constraints);
        }
        setContentPane(panel1); //setta il contenuto della finestra

        panel1.setBorder(new EmptyBorder(0, 5, 5, 5)); // margini laterali griglia
    }

    GiocoView(int x, int y) {
        this(x, y, false);
    }

    GiocoView() {

        this(10, 10); // larghezza,lunghezza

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

        public CampoMinato(GiocoView.CampoMinato x) {
            this.larghezza = x.larghezza;
            this.altezza = x.altezza;
            CampoMinato = new Cella[altezza][larghezza]; // dichiaro matrice. gli passo i parametri
            setLayout(new GridLayout(altezza, larghezza)); //  impostato il layout

            //creo un loop denrto ad un loop per creare e aggiungere le celle del campo minato al pannello
        for (int i = 0; i < altezza; i++) {
                for (int j = 0; j < larghezza; j++) {
                    CampoMinato[i][j] = new Cella(x.getCella(j, i)); //istanziato un nuovo oggetto Cella. j ed i sono le coordinate. x = cella coperta
                    add(CampoMinato[i][j]);//aggiungo la cella al campo minato
                }
            }
            setVisible(true); // rende visibile all'iterno della finestra
        }


        public ArrayList<Cella> getButtons() {
            ArrayList<Cella> celle = new ArrayList<>(larghezza * altezza);//oggetto ArrayList chiamato celle

            for (int i = 0; i < altezza; i++) {
                for (int j = 0; j < larghezza; j++) {
                    celle.add(CampoMinato[i][j]);
                }
            }
            return celle;
        }

        // aggiorna una specifica cella del campo minato
        public Cella getCella(int x, int y) {
            return CampoMinato[y][x];
        }

        public void updateCella(int x, int y, String valore) {
            Cella cella = CampoMinato[y][x];
            cella.setText(valore); //Imposta il testo della cella

          //  modificare il colore del testo della cella in base al valore specificato:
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
        if (!(arg instanceof ArrayList)) return;
        if(((ArrayList<?>) arg).get(0) instanceof Cella) {
            gamePanel.setVisible(false); // Evitiamo che Java Swing aggiorni il pannello mentre aggiorniamo i bottoni
            ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
            for (Cella cella : changedList) {
                gamePanel.updateCella(cella.x, cella.y, cella.getTestuale());
            }
            gamePanel.setVisible(true);
        } else if(((ArrayList<?>) arg).get(0) instanceof Player) {
            System.out.println("doing this");
            ArrayList<Player> players = (ArrayList<Player>) arg;
            DefaultListModel<String> turni = new DefaultListModel<>();
            for(Player player : players) {
                StringBuilder playerString = new StringBuilder(player.username);
                if (player.isAdmin()) {
                    playerString.append("[ADMIN]");
                }
                turni.addElement(playerString.toString());
            }
            this.turni.setModel(turni);
        }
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

         new GiocoView(10, 10, true);
    }
}