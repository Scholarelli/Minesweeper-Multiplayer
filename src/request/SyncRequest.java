package request;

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