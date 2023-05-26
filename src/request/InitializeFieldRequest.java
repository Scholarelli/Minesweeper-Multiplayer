package request;

import client.Cella;
import server.Player;

import java.util.ArrayList;

public class InitializeFieldRequest extends Request {
    public int width;
    public int height;
    public int bombs;
    public ArrayList<ArrayList<Cella>> field;

    public ArrayList<Player> players;


    public InitializeFieldRequest() {
        super();
    }
    public InitializeFieldRequest(String lobbyName) {
        this(lobbyName, 0, 0, 0, null);
    }

    public InitializeFieldRequest(String lobbyName, int width, int height, int bombs, ArrayList<ArrayList<Cella>> field) {
        super(lobbyName);
        this.width = width;
        this.height = height;
        this.bombs = bombs;
        this.field = field;
        this.players = null;
    }


    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public ArrayList<ArrayList<Cella>> getField() {
        return field;
    }

    public void setField(ArrayList<ArrayList<Cella>> field) {
        this.field = field;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public int getBombs() {
        return bombs;
    }

    public void setBombs(int bombs) {
        this.bombs = bombs;
    }
}