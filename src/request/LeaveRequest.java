package request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;

public class LeaveRequest extends Request {
    public LeaveRequest(@JsonProperty("sender_lobby") String lobbyName) {
        super(lobbyName);
        type = Type.LEAVE;
    }
}