package client;

import server.Player;

import java.util.ArrayList;
import java.util.Observable;

public class GiocoMultiPlayerModel extends Observable {
    String lobbyName;
    String username;
    public ArrayList<Player> players = new ArrayList<>();
    private int currentTurn = 0;


    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = (ArrayList<Player>) players.clone();
        for(Player player : players) {
            if(player.username.equals(username)) {
                player.username += " (you)";
            }
        }
        setChanged();
        notifyObservers(players);
    }

    public boolean isClientTurn(){
        return (players.get(currentTurn).username.split(" ")[0].equals(username));
    }
    public void nextTurn() {
        currentTurn++;
        if(currentTurn >= players.size()) currentTurn = 0;
    }
}