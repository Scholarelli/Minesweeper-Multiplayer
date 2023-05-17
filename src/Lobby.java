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

    Lobby(String name, String password) {
        this.name = name;
        this.password = password;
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
        return this.players.size();
    }
}