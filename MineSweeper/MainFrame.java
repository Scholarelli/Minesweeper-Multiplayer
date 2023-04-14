package MineSweeper;

import javax.swing.*;

public class MainFrame extends JFrame {
    private JButton buttone_Singleplayer;
    private JButton buttone_Multyplayer;
    private JButton buttone_uscita;
    private JPanel MenuPrincipale;
    private JLabel TitoloPrincipale;


    public MainFrame(){

        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(MenuPrincipale);
        pack();// setta le dimensioni in modo tale che ogni componente si ala suo interno
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        setVisible(true); // rende la finestra visibile
        MenuPrincipale.setVisible(true);


    }


    public static void main(String[] args) {



            MainFrame pagina = new MainFrame();





    }
}
