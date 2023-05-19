package request;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;

public class KickRequest extends LeaveRequest {
    @JsonProperty("kicked_address")
    public InetAddress kickedAddress;

    @JsonCreator
    public KickRequest(
            @JsonProperty("sender_lobby") String lobbyName,
            @JsonProperty("kicked_address") InetAddress kickedAddress) {
        super(lobbyName);
        this.kickedAddress = kickedAddress;
        requestType = RequestType.KICK;
    }
}