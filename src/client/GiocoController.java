package client;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class GiocoController implements MouseListener, Controller {
    protected GiocoView giocoView;
    protected Campo campo;

    GiocoController() {
        this(new Campo());
    }

    GiocoController(Campo campo) {
        this.campo = campo;
    }
    GiocoController(Campo campo, GiocoView giocoView) {
        this.giocoView = giocoView;
        this.campo = campo;
        this.giocoView.addMouseListenerButtons(this);
        campo.addObserver(giocoView);
        giocoView.updateFlagsCounter(campo.getBombsCounter());
    }

    @Override
    public GiocoView getNewView() {
        this.giocoView = new GiocoView(campo.getColumns(), campo.getRows());
        campo.addObserver(giocoView);
        giocoView.updateFlagsCounter(campo.getBombsCounter());
        this.giocoView.addMouseListenerButtons(this);
        return this.giocoView;
    }

    @Override
    public void disposeOfView() {
        campo.deleteObserver(giocoView);
        giocoView.dispose();
        giocoView = null;
    }


    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        GiocoView.CampoMinato.Cella bottone = (GiocoView.CampoMinato.Cella) e.getSource();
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
                giocoView.updateFlagsCounter(campo.getBombsCounter());
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            if (statoCella != StatoCella.Scoperta) {
                campo.toggleBandiera(x, y);
                campo.notifyObservers();
                giocoView.updateFlagsCounter(campo.getBombsCounter());
            }
        }
        if (campo.hasLost()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(giocoView, "HAI PERSO"));
            giocoView.removeMouseListenerButtons(this);
            campo.rivelaTutto();
        } else if (campo.hasWon()) {
            JOptionPane.showMessageDialog(giocoView, "HAI VINTO");
            giocoView.removeMouseListenerButtons(this);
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