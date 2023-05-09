package request;
import java.net.InetAddress;

public class KickRequest extends LeaveRequest {
    public InetAddress kickedAddress;

    KickRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
    }
}