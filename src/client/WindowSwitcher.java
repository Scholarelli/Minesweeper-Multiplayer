package client;

import request.InitializeFieldRequest;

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
    ServerCommunicator serverCommunicator;

    WindowSwitcher() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.serverCommunicator = new ServerCommunicator("127.0.0.1", 8888);
        listaLobbyController = new ListaLobbyController(serverCommunicator);
        lobbyController = new LobbyController(serverCommunicator);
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

    public void switchWindow(Window chosenWindow) {
        switch (chosenWindow) {
            case Game: {
                InitializeFieldRequest request = serverCommunicator.getInitializeFieldRequest();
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
        if (!(arg instanceof Window)) return;
        switchWindow((Window) arg);
    }

    static void showError(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
    }
    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}