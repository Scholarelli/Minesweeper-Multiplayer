import java.net.InetAddress;
import java.net.InetSocketAddress;

public class Player {
    public String username;
    public InetAddress address;
    public boolean admin = false;

    Player(String username, InetAddress address, boolean admin) {
        this.username = username;
        this.address = address;
        this.admin = false;
    }
    Player(String username, String address, int port) {
        this(username, new InetSocketAddress(address, port).getAddress(), false);
    }
    Player(String username, InetAddress address) {
        this(username, address, false);
    }
    Player(String username, String address, int port, boolean admin) {
        this(username, new InetSocketAddress(address, port).getAddress(), true);
    }

    public boolean isAdmin() {
        return admin;
    }

    public void makeAdmin() {
        this.admin = true;
    }
}