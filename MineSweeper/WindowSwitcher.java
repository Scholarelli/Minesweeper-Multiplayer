package MineSweeper;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.nio.channels.SocketChannel;
import java.util.Observable;
import java.util.Observer;

public class WindowSwitcher extends JFrame implements Observer {
    Controller currentController;
    MainFrameController mainFrameController = new MainFrameController();
    GiocoController giocoController = new GiocoController();
    ListaLobbyController listaLobbyController = new ListaLobbyController();

    WindowSwitcher() {
        setLocationRelativeTo(null);
        mainFrameController.addObserver(this);
        listaLobbyController.addObserver(this);
        switchContentPane(mainFrameController);
    }

    private void switchContentPane(Controller controller) {
        if (currentController != null) currentController.disposeOfView();
        currentController = controller;
        setVisible(false);
        setContentPane(controller.getNewView().getContentPane());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void switchWindow(Window chosenWindow) {
        switch (chosenWindow) {
            case Game:
                giocoController.campo.crea(40, 40, 500);
                switchContentPane(giocoController);
                break;
            case LobbyList:
                switchContentPane(listaLobbyController);
                break;
            case Menu:
                switchContentPane(mainFrameController);
                break;
        }
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof Window)) return;
        switchWindow((Window) arg);
    }
}