package MineSweeper;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JButton bottone_Singleplayer;
    private JButton bottone_Multyplayer;
    private JButton bottone_uscita;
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
        MenuPrincipale.setBackground(new Color(154, 154, 154));
        bottone_Multyplayer.setFocusPainted(false);
        bottone_Singleplayer.setFocusPainted(false);
        bottone_uscita.setFocusPainted(false);
        bottone_uscita.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottone_Multyplayer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottone_Singleplayer.setFont(new Font("Segoe UI", Font.BOLD, 14));

    }


    public static void main(String[] args) {



            MainFrame pagina = new MainFrame();





    }
}
