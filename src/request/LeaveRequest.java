package request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LeaveRequest extends Request {
    public LeaveRequest(@JsonProperty("sender_lobby") String lobbyName) {
        super(lobbyName);
        requestType = RequestType.LEAVE;
    }
}