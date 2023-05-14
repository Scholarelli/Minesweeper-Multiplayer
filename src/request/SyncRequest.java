package request;
import java.net.InetAddress;
import java.util.Optional;

public class SyncRequest extends Request {
    Optional<String[][]> field;
    Optional<String> gameStatus;

    public SyncRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.SYNC;
    }
}