package server;

import com.sun.istack.internal.NotNull;

import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.HashMap;

public class Lobby {
    public String name;
    public String password;
    public HashMap<InetSocketAddress, Player> players = new HashMap<>();
    public boolean isPrivate = false;
    private boolean hasAdmin = false;
    private int joinedUsers = 0;

    Lobby(String name, String password) {
        this.name = name;
        this.password = password;
        if(this.password != null && this.password.isEmpty()) this.password = null;
    }

    Lobby(String name) {
        this(name, null);
    }

    public void addPlayer(String username, InetSocketAddress address, SocketChannel playerSocket) {
        Player player = new Player(username, address, playerSocket);
        if (!hasAdmin) {
            player.admin = true;
            hasAdmin = true;
        }
        players.put(address, player);
    }

    public void removePlayer(@NotNull String username) {
        for (Player player : players.values()) {
            if(player.username.equals(username)) {
                players.remove(player.address, player);
                if (player.isAdmin()) hasAdmin = false;
                return;
            }
        }
    }

    public Player removePlayer(@NotNull InetSocketAddress address) {
        Player player = players.get(address);
        if(player == null) return null;
        players.remove(address);
        if (player.isAdmin()) {
            hasAdmin = false;
            return getNewAdmin();
        }
        return null;
    }

    private Player getNewAdmin() {
        for (Player player : players.values()) {
            player.admin = true;
            hasAdmin = true;
            return player;
        }
        return null;
    }

    public int getPlayerCount() {
        return this.joinedUsers++;
    }


    public boolean hasPassword() {
        return password != null;
    }

    public boolean isEmpty() {
        return this.players.size() == 0;
    }
}