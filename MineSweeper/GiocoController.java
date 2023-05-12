package MineSweeper;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class GiocoController implements MouseListener, Controller {
    protected Gioco gioco;
    protected Campo campo;

    GiocoController() {
        this(new Campo());
    }

    GiocoController(Campo campo) {
        this.campo = campo;
    }
    GiocoController(Campo campo, Gioco gioco) {
        this.gioco = gioco;
        this.campo = campo;
        this.gioco.addMouseListenerButtons(this);
        campo.addObserver(gioco);
        gioco.updateFlagsCounter(campo.getBombsCounter());
    }

    @Override
    public JFrame getNewView() {
        this.gioco = new Gioco(campo.getColumns(), campo.getRows());
        campo.addObserver(gioco);
        gioco.updateFlagsCounter(campo.getBombsCounter());
        this.gioco.addMouseListenerButtons(this);
        return this.gioco;
    }

    @Override
    public void disposeOfView() {
        campo.deleteObserver(gioco);
        gioco.dispose();
        gioco = null;
    }


    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        Gioco.Campominato.Cella bottone = (Gioco.Campominato.Cella) e.getSource();
        int x = bottone.x;
        int y = bottone.y;
        StatoCella statoCella = campo.getStato(x, y);
        if (SwingUtilities.isLeftMouseButton(e)) {
            if (statoCella == StatoCella.Coperta) {
                campo.rivelaAdiacenti(x, y);
                campo.notifyObservers();
            } else if (statoCella == StatoCella.Bandiera) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
                gioco.updateFlagsCounter(campo.getBombsCounter());
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            if (statoCella != StatoCella.Scoperta) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
                gioco.updateFlagsCounter(campo.getBombsCounter());
            }
        }
        if (campo.hasLost()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(gioco, "HAI PERSO"));
            gioco.removeMouseListenerButtons(this);
            campo.rivelaTutto();
        } else if (campo.hasWon()) {
            JOptionPane.showMessageDialog(gioco, "HAI VINTO");
            gioco.removeMouseListenerButtons(this);
        }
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