import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Optional;

public class Lobby {
    public String name;
    public String password;
    public ArrayList<Player> players = new ArrayList<Player>();
    public boolean isPrivate = false;
    private boolean hasAdmin = false;
    private int joinedUsers = 0;

    Lobby(String name, String password) {
        this.name = name;
        this.password = password;
        if(this.password != null && this.password.isEmpty()) password = null;
    }

    Lobby(String name) {
        this(name, null);
    }

    public void addPlayer(String username, InetAddress address) {
        Player player = new Player(username, address);
        if (!hasAdmin) {
            player.admin = true;
            hasAdmin = true;
        }
        players.add(player);
    }

    public int getPlayerCount() {
        return this.joinedUsers++;
    }


    public boolean hasPassword() {
        return password != null;
    }
}