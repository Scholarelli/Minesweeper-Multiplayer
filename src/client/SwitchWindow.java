package client;

import request.InitializeFieldRequest;
import request.JoinSuccess;
import request.Message;

public class SwitchWindow {
    Window switchTo;
    Message switchInfo;


    public SwitchWindow(Window switchTo, Message switchInfo) {
        this.switchTo = switchTo;
        this.switchInfo = switchInfo;
    }

    static SwitchWindow toLobby(JoinSuccess success){
        return new SwitchWindow(Window.Lobby, success);
    }


    static SwitchWindow toMenu() {
        return new SwitchWindow(Window.Menu, null);
    }

    static SwitchWindow toLobbyList() {
        return new SwitchWindow(Window.LobbyList, null);
    }

    static SwitchWindow toGame() {
        return new SwitchWindow(Window.Game, null);
    }

    static SwitchWindow toGame(InitializeFieldRequest initializeFieldRequest) {
        return new SwitchWindow(Window.Game, initializeFieldRequest);
    }

}