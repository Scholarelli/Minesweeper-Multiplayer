package server;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sun.istack.internal.NotNull;

import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.HashMap;

public class Lobby {
    public String name;
    public String password;
    @JsonIgnore
    public HashMap<InetSocketAddress, Player> players = new HashMap<>();
    @JsonIgnore
    public boolean isPrivate = false;
    @JsonIgnore
    private boolean hasAdmin = false;
    @JsonIgnore
    private int joinedUsers = 0;
    @JsonIgnore
    public boolean discoverable = true;

    @JsonCreator
    Lobby(@JsonProperty("name") String name, @JsonProperty("password") String password) {
        this.name = name;
        this.password = password;
        if (this.password != null && this.password.isEmpty()) this.password = null;
    }

    Lobby(String name) {
        this(name, null);
    }

    public Player addPlayer(String username, InetSocketAddress address, SocketChannel playerSocket) {
        Player player = new Player(username, address, playerSocket);
        if (!hasAdmin) {
            player.admin = true;
            hasAdmin = true;
        }
        players.put(address, player);
        return player;
    }

    public void removePlayer(@NotNull String username) {
        for (Player player : players.values()) {
            if (player.username.equals(username)) {
                players.remove(player.address, player);
                if (player.isAdmin()) hasAdmin = false;
                return;
            }
        }
    }

    public Player removePlayer(@NotNull InetSocketAddress address) {
        Player player = players.get(address);
        if (player == null) return null;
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

    @JsonIgnore
    public int getPlayerCount() {
        return this.joinedUsers++;
    }


    public boolean hasPassword() {
        return password != null;
    }

    @JsonIgnore
    public boolean isEmpty() {
        return this.players.size() == 0;
    }

    public void gameStarted() {
        this.discoverable = false;
    }
}