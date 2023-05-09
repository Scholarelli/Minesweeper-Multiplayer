package request;
import java.net.InetAddress;
import java.util.Optional;

public class JoinRequest extends Request {
    Optional<String> password;

    JoinRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.JOIN;
    }
}