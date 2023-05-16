package request;
import java.net.InetAddress;
import java.util.Optional;

public class SyncRequest extends Request {
    String[][] field;
    String gameStatus;

    public SyncRequest(String lobbyName) {
        super(lobbyName);
        field = null;
        gameStatus = null;
        requestType = RequestType.SYNC;
    }
}