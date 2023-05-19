package request;

import java.util.ArrayList;

public class InitializeFieldRequest extends Request {
    public int width;
    public int height;
    public int bombs;
    public ArrayList<ArrayList<String>> field;

    public ArrayList<String> players;


    public InitializeFieldRequest() {
        super();
        this.requestType = RequestType.INITIALIZE;
    }
    public InitializeFieldRequest(String lobbyName) {
        this(lobbyName, 0, 0, 0, null);
    }

    public InitializeFieldRequest(String lobbyName, int width, int height, int bombs, ArrayList<ArrayList<String>> field) {
        super(lobbyName);
        this.width = width;
        this.height = height;
        this.bombs = bombs;
        this.field = field;
        this.requestType = RequestType.INITIALIZE;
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

    public ArrayList<ArrayList<String>> getField() {
        return field;
    }

    public void setField(ArrayList<ArrayList<String>> field) {
        this.field = field;
    }

    public ArrayList<String> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<String> players) {
        this.players = players;
    }

    public int getBombs() {
        return bombs;
    }

    public void setBombs(int bombs) {
        this.bombs = bombs;
    }
}