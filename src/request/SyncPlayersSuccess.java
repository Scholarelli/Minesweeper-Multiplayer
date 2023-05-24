package request;

import server.Player;

import java.util.ArrayList;

public class SyncPlayersSuccess extends Success {
    ArrayList<Player> players;

    public SyncPlayersSuccess() {

    }
    public SyncPlayersSuccess(String message) {
        super(message);
    }

    public SyncPlayersSuccess(String message, ArrayList<Player> players) {
        super(message);
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }
}