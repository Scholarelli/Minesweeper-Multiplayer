package client;

import java.util.ArrayList;
import java.util.Observable;

public class ListaLobbyModel extends Observable {
    public ArrayList<String> listaLobby = new ArrayList<>();
    public ArrayList<Boolean> hasPassword = new ArrayList<>();


    public void update(ArrayList<String[]> lobbies) {
        setChanged();
        listaLobby.clear();
        hasPassword.clear();
        listaLobby.ensureCapacity(lobbies.size());
        hasPassword.ensureCapacity(lobbies.size());
        for (String[] lobby : lobbies) {
            listaLobby.add(lobby[0]);
            if (lobby.length == 1 || lobby[1] == null)
                hasPassword.add(false);
            else
                hasPassword.add(true);
        }
        notifyObservers(lobbies);
    }

    public String getLobbyName(int index) {
        return listaLobby.get(index);
    }

}