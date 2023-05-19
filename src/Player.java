import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

public class Player {
    public String username;
    public InetSocketAddress address;
    public SocketChannel socket;
    public boolean admin = false;

    Player(String username, InetSocketAddress address, boolean admin) {
        this.username = username;
        this.address = address;
        this.admin = false;
    }
    Player(String username, String address, int port) {
        this(username, new InetSocketAddress(address, port), false);
    }
    Player(String username, InetSocketAddress address) {
        this(username, address, false);
    }

    Player(String username, InetSocketAddress address, SocketChannel socket) {
        this(username, address, false);
        this.socket = socket;
    }
    Player(String username, String address, int port, boolean admin) {
        this(username, new InetSocketAddress(address, port), true);
    }

    public boolean isAdmin() {
        return admin;
    }

    public void makeAdmin() {
        this.admin = true;
    }
}