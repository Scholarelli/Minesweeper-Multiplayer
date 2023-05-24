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
    ServerListener serverListener;

    ServerConnection serverConnection;
    WindowSwitcher() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.serverConnection = new ServerConnection("127.0.0.1", 8888);
        this.serverCommunicator = new ServerSender(serverConnection);
        this.serverListener = new ServerListener(serverConnection);
        listaLobbyController = new ListaLobbyController(serverCommunicator, serverConnection, serverListener);
        lobbyController = new LobbyController(serverCommunicator, serverConnection, serverListener);
//        giocoControllerMultiplayer = new GiocoControllerMultiplayer(giocoController.campo, serverCommunicator);
        setLocationRelativeTo(null);
        mainFrameController.addObserver(this);
        listaLobbyController.addObserver(this);
        lobbyController.addObserver(this);
        switchContentPane(mainFrameController);
    }

    private void switchContentPane(Controller controller) {
        JFrame newView = controller.getNewView();
        if (newView == null) return;
        if (currentController != null) currentController.disposeOfView();
        currentController = controller;
        setVisible(false);
        setContentPane(newView.getContentPane());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void switchWindow(SwitchWindow chosenWindow) {
        switch (chosenWindow.switchTo) {
            case Game: {
                InitializeFieldRequest request = (InitializeFieldRequest) chosenWindow.switchInfo;
                if (request == null) {
                    ParametriCampo parametriCampo = ParametriCampo.getDialog();
                    if (parametriCampo == null) break;
                    giocoController.campo.crea(parametriCampo.rows, parametriCampo.columns, parametriCampo.bombs);
                } else {
//                    giocoControllerMultiplayer.campo.crea(request);
                }
                if (currentController.equals(mainFrameController))
                    switchContentPane(giocoController);
                else {
//                    switchContentPane(giocoControllerMultiplayer);
                }
            }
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