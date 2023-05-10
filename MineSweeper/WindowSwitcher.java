package MineSweeper;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Observable;
import java.util.Observer;

public class WindowSwitcher extends JFrame implements Observer {
    MainFrameController mainFrameController = new MainFrameController(new MainFrame());
    GiocoController giocoController = new GiocoController();

    WindowSwitcher() {
        setLocationRelativeTo(null);
        mainFrameController.addObserver(this);
        switchContentPane(mainFrameController.mainFrame);
    }

    private void switchContentPane(JFrame jFrame) {
        setVisible(false);
        setContentPane(jFrame.getContentPane());
        setVisible(true);
        pack();
        setLocationRelativeTo(null);
    }

    public void switchWindow(String windowName) {
        switch (windowName) {
            case "singleplayer": {
                giocoController.campo.crea(40, 40, 500);
                switchContentPane(giocoController.getNewView());
            }
        }
    }
    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof String)) return;
        switchWindow(((String) arg).toLowerCase());
    }
}