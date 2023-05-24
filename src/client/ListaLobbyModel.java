package client;

import server.Lobby;

import java.util.ArrayList;
import java.util.Observable;

public class ListaLobbyModel extends Observable {
    public ArrayList<String> listaLobby = new ArrayList<>();
    public ArrayList<Boolean> hasPassword = new ArrayList<>();


    public void update(ArrayList<Lobby> lobbies) {
        setChanged();
        listaLobby.clear();
        hasPassword.clear();
        listaLobby.ensureCapacity(lobbies.size());
        hasPassword.ensureCapacity(lobbies.size());
        for (Lobby lobby : lobbies) {
            listaLobby.add(lobby.name);
            hasPassword.add(lobby.hasPassword());
        }
        notifyObservers(lobbies);
    }

    public String getLobbyName(int index) {
        return listaLobby.get(index);
    }

}