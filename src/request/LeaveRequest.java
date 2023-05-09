package request;
import java.net.InetAddress;

public class LeaveRequest extends Request {
    LeaveRequest(String lobbyName, InetAddress address) {
        super(lobbyName, address);
        type = Type.LEAVE;
    }
}