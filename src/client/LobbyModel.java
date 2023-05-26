package client;

import server.Player;

import java.util.ArrayList;
import java.util.Observable;

public class LobbyModel extends Observable  {
    String lobbyName = null;
    String username = null;
    boolean admin = false;
    public ArrayList<Player> players = new ArrayList<>();

    public void update(ArrayList<Player> players) {
        setChanged();
        this.players = (ArrayList<Player>) players.clone();
        for(Player player : players) {
            if(player.username.equals(username)) {
                player.username += " (you)";
                if(player.admin) admin = true;
            }
        }
        notifyObservers(players);
    }
}