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
        this.players.clear();
        this.isAdmin.clear();
        for (int i = 0; i < players.size(); i++) {
            String[] player = players.get(i);
            this.players.add(player[0]);
            if (player.length == 2 || player[2] == null)
                isAdmin.add(false);
            else
                isAdmin.add(true);
            if (player[0].equals(you)) {
                String[] you = player.clone();
                you[0] = String.format("%s (%s)", player[0], "you");
                players.set(i, you);
            }
        }
        notifyObservers(players);
    }
}