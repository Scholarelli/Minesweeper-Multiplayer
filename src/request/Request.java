package request;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Optional;

enum Type {
    JOIN,
    KICK,
    LEAVE,
    SYNC,
}
public abstract class Request {
    public Type type;
    public InetAddress senderAddress;
    public String lobbyName;

    Request(String lobbyName, InetAddress address) {
        this.lobbyName = lobbyName;
        this.senderAddress = address;
    }
}