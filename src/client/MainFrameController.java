package client;

import javax.swing.*;
import java.awt.event.*;
import java.util.Observable;

public class MainFrameController extends Observable implements ActionListener, Controller {
    protected MainFrameView mainFrameView;
    MainFrameController() {

    }
    MainFrameController(MainFrameView mainFrameView) {
        this.mainFrameView = mainFrameView;
        mainFrameView.addController(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        handleClick(clickedButton);
    }

    public void handleClick(JButton button) {
        setChanged();
        if(button == mainFrameView.bottone_uscita) {
            mainFrameView.dispatchEvent(new WindowEvent(mainFrameView, WindowEvent.WINDOW_CLOSING));
        } else if (button == mainFrameView.bottone_Multyplayer) {
            notifyObservers(SwitchWindow.toLobbyList());
        } else if (button == mainFrameView.bottone_Singleplayer) {
            notifyObservers(SwitchWindow.toGame());
        }
    }

    @Override
    public JFrame getNewView() {
        this.mainFrameView = new MainFrameView();
        this.mainFrameView.addController(this);
        return this.mainFrameView;
    }

    @Override
    public void disposeOfView() {
        this.mainFrameView.dispose();
        this.mainFrameView = null;
    }
}