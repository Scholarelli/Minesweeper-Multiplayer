package MineSweeper;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class GiocoController implements MouseListener {
    Gioco gioco;
    Campo campo;

    GiocoController(Campo campo, Gioco gioco) {
        this.gioco = gioco;
        this.campo = campo;
        campo.addObserver(gioco);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        Gioco.Campominato.Cella bottone = (Gioco.Campominato.Cella) e.getSource();
        int x = bottone.x;
        int y = bottone.y;
        StatoCella statoCella = campo.getStato(x, y);
//        String valore = null;
        if (SwingUtilities.isLeftMouseButton(e)) {
            if (statoCella == StatoCella.Coperta) {
                campo.rivelaAdiacenti(x, y);
                campo.notifyObservers();
            }
            else if (statoCella == StatoCella.Bandiera) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            if (statoCella == StatoCella.Coperta) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
            }
        }
//        if (valore != null) {
//            gioco.updateCella(x, y, valore);
//            if (valore.equals("-1")) {
//                JOptionPane.showMessageDialog(gioco, "HAI PERSO");
//                gioco.removeMouseListenerButtons(this);
//            }
//        }
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}