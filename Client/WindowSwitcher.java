package Client;

import javax.swing.*;
import java.util.Observable;
import java.util.Observer;

public class WindowSwitcher extends JFrame implements Observer {
    Controller currentController;
    MainFrameController mainFrameController = new MainFrameController();
    GiocoController giocoController = new GiocoController();
    ListaLobbyController listaLobbyController;
    LobbyController lobbyController;

    WindowSwitcher() {
        ServerCommunicator serverCommunicator = new ServerCommunicator("127.0.0.1", 8888);
        listaLobbyController = new ListaLobbyController(serverCommunicator);
        lobbyController = new LobbyController(serverCommunicator);
        setLocationRelativeTo(null);
        mainFrameController.addObserver(this);
        listaLobbyController.addObserver(this);
        lobbyController.addObserver(this);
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
                ParametriCampo parametriCampo = ParametriCampo.getDialog();
                if (parametriCampo != null) {
                    giocoController.campo.crea(parametriCampo.rows, parametriCampo.columns, parametriCampo.bombs);
                    switchContentPane(giocoController);
                }
                break;
            case LobbyList:
                switchContentPane(listaLobbyController);
                break;
            case Lobby:
                switchContentPane(lobbyController);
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