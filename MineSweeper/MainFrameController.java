package MineSweeper;

import javax.swing.*;
import java.awt.event.*;
import java.util.Observable;

public class MainFrameController extends Observable implements ActionListener, Controller {
    protected MainFrame mainFrame;
    MainFrameController() {

    }
    MainFrameController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        mainFrame.addController(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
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
    public JFrame getNewView() {
        this.mainFrame = new MainFrame();
        this.mainFrame.addController(this);
        return this.mainFrame;
    }

    @Override
    public void disposeOfView() {
        this.mainFrame.dispose();
        this.mainFrame = null;
    }
}