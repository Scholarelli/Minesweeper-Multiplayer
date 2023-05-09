import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.junit.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Optional;

enum Type {
    JOIN,
    KICK,
    LEAVE,
    SYNC,
}
abstract class Request {
    public Type type;
    public InetAddress senderAddress;
    public String lobbyName;

    Request(String lobbyName, InetAddress address) {
        this.lobbyName = lobbyName;
        this.senderAddress = address;
    }
}

class JoinRequest extends Request {
    Optional<String> password;

    JoinRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.JOIN;
    }

    @Test
    public void serializeTest() {
    }
}

class LeaveRequest extends Request {
    LeaveRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.LEAVE;
    }
}

class KickRequest extends LeaveRequest {
    public InetAddress kickedAddress;
    KickRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
    }
}
class SyncRequest extends Request {
    Optional<String[][]> field;
    Optional<String> gameStatus;
    SyncRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.SYNC;
    }
}