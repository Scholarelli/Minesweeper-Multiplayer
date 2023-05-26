package client;

import request.InitializeFieldRequest;
import request.JoinSuccess;

import javax.swing.*;
import java.awt.*;
import java.util.Observable;
import java.util.Observer;

public class WindowSwitcher extends JFrame implements Observer {
    Controller currentController;
    MainFrameController mainFrameController = new MainFrameController();
    GiocoController giocoController = new GiocoController();
    GiocoControllerMultiplayer giocoControllerMultiplayer;
    ListaLobbyController listaLobbyController;
    LobbyController lobbyController;
    ServerSender serverCommunicator;

    ServerConnection serverConnection;
    WindowSwitcher() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.serverConnection = new ServerConnection("127.0.0.1", 8888);
        this.serverCommunicator = new ServerSender(serverConnection);
        listaLobbyController = new ListaLobbyController(serverCommunicator, serverConnection);
        lobbyController = new LobbyController(serverCommunicator, serverConnection);
        giocoControllerMultiplayer = new GiocoControllerMultiplayer(giocoController.campo, serverCommunicator, serverConnection);
        mainFrameController.addObserver(this);
        listaLobbyController.addObserver(this);
        lobbyController.addObserver(this);
        switchContentPane(mainFrameController);
        setLocationRelativeTo(null);
    }

    private void switchContentPane(Controller controller) {
        JFrame newView = controller.getNewView();
        if (newView == null) return;
        if (currentController != null) currentController.disposeOfView();
        currentController = controller;
        setVisible(false);
        setContentPane(newView.getContentPane());
        pack();
        setVisible(true);
    }

    public void switchWindow(SwitchWindow chosenWindow) {
        switch (chosenWindow.switchTo) {
            case Game: {
                if(currentController.equals(mainFrameController)) {
                    ParametriCampo parametriCampo = ParametriCampo.getDialog();
                    if (parametriCampo == null) break;
                    giocoController.campo.crea(parametriCampo.rows, parametriCampo.columns, parametriCampo.bombs);
                    switchContentPane(giocoController);
                    break;
                }
                InitializeFieldRequest request = (InitializeFieldRequest) chosenWindow.switchInfo;
                if (request == null) {
                    ParametriCampo parametriCampo = ParametriCampo.getDialog();
                    if (parametriCampo == null) break;
                    giocoController.campo.crea(parametriCampo.rows, parametriCampo.columns, parametriCampo.bombs);
                    giocoControllerMultiplayer.initialize(null, lobbyController.model);
                } else {
                    giocoControllerMultiplayer.initialize(request, lobbyController.model);
                }
                switchContentPane(giocoControllerMultiplayer);
            }
            break;
            case LobbyList: {
                switchContentPane(listaLobbyController);
                break;
            }
            case Lobby: {
                switchContentPane(lobbyController);
                lobbyController.setModel((JoinSuccess) chosenWindow.switchInfo);
                break;
            }
            case Menu: {
                switchContentPane(mainFrameController);
                break;
            }
        }
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof SwitchWindow)) return;
        switchWindow((SwitchWindow) arg);
    }

    static void showError(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
    }
    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}