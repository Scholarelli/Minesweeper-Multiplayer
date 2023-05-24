package request;

import server.Player;

import java.util.ArrayList;

public class JoinSuccess extends Success{
    String lobbyName;
    Player newPlayer;
    ArrayList<Player> players;
    public JoinSuccess() {
    }

    public JoinSuccess(String message) {
        super(message);
    }

    public JoinSuccess(String message, Player newPlayer) {
        super(message);
        this.newPlayer = newPlayer;
    }

    public Player getNewPlayer() {
        return newPlayer;
    }

    public void setNewPlayer(Player newPlayer) {
        this.newPlayer = newPlayer;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }
}