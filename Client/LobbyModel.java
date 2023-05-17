package Client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Observable;

public class LobbyModel extends Observable  {
    String you = null;
    public ArrayList<String> players = new ArrayList<>();
    public ArrayList<Boolean> isAdmin = new ArrayList<>();

    public void update(ArrayList<String[]> players) {
        setChanged();
        players.clear();
        isAdmin.clear();
        for (String[] player : players) {
            this.players.add(player[0]);
            if (player.length == 2 || player[2] == null)
                isAdmin.add(false);
            else
                isAdmin.add(true);
            if (player[0].equals(you)) {
                player[0] = String.format("%s (%s)", player[0], you);
            }
        }
        notifyObservers(players);
    }
}