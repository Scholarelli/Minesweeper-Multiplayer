package MineSweeper;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.util.Observable;

public class MainFrameController extends Observable implements MouseListener {
    protected MainFrame mainFrame;
    MainFrameController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        mainFrame.addMouseListener(this);
    }
    @Override
    public void mouseClicked(MouseEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        handleClick(clickedButton);
    }

    public void handleClick(JButton button) {
        if(button == mainFrame.bottone_uscita) {
            mainFrame.dispatchEvent(new WindowEvent(mainFrame, WindowEvent.WINDOW_CLOSING));
        } else if (button == mainFrame.bottone_Multyplayer) {
            setChanged();
            notifyObservers(Window.LobbyList);
        } else if (button == mainFrame.bottone_Singleplayer) {
            setChanged();
            notifyObservers(Window.Game);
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
}