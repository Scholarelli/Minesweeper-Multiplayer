package MineSweeper;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class GiocoController implements MouseListener, Observer {
    Gioco gioco;
    Campo campo;

    GiocoController(Campo campo, Gioco gioco) {
        this.gioco = gioco;
        this.campo = campo;
        campo.addObserver(this);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        Gioco.Campominato.Cella bottone = (Gioco.Campominato.Cella) e.getSource();
        int x = bottone.x;
        int y = bottone.y;
        StatoCella statoCella = campo.getStato(x, y);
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

    @Override
    public void update(Observable o, Object arg) {
        boolean perso = false;
        ArrayList<Cella> changedList = (ArrayList<Cella>) arg;
        for (Cella cella : changedList) {
            if (cella.getValue() == -1) perso = true;
            gioco.updateCella(cella.x,cella.y, cella.getTestuale());
        }

        if (perso) {
            JOptionPane.showMessageDialog(gioco, "HAI PERSO");
                gioco.removeMouseListenerButtons(this);
        }
    }
}