import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Optional;

public class Lobby {
    public String name;
    private Optional<String> password;
    private ArrayList<Player> players = new ArrayList<Player>();
    public boolean isPrivate = false;

    Lobby(String name, String password) {
        this.name = name;
        this.password = Optional.ofNullable(password);
    }

    Lobby(String name) {
        new Lobby(name, null);
    }

    public void addPlayer(String username, InetAddress address) {
        players.add(new Player(username, address));
    }
}