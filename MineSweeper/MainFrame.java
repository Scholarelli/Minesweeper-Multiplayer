package MineSweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;

public class MainFrame extends JFrame {
    protected JButton bottone_Singleplayer;
    protected JButton bottone_Multyplayer;
    protected JButton bottone_uscita;
    private JPanel MenuPrincipale;
    private JLabel TitoloPrincipale;


    public MainFrame() {

        setTitle("Mine Sweeper");
        setLocationRelativeTo(null); // quando apre la finestra la genera al centro
        setContentPane(MenuPrincipale);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // ritorna alla finestra quando chiudi
        MenuPrincipale.setBackground(new Color(154, 154, 154));
        bottone_Multyplayer.setFocusPainted(false);
        bottone_Singleplayer.setFocusPainted(false);
        bottone_uscita.setFocusPainted(false);
        bottone_uscita.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottone_Multyplayer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottone_Singleplayer.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    public void addController(ActionListener mouseListener) {
        bottone_Singleplayer.addActionListener(mouseListener);
        bottone_Multyplayer.addActionListener(mouseListener);
        bottone_uscita.addActionListener(mouseListener);
    }

    public static void main(String[] args) {
        MainFrame pagina = new MainFrame();
    }
}