package request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;

public class GetLobbyRequest extends Request{
    public GetLobbyRequest(
            @JsonProperty("sender_address") InetAddress address) {
        super("", address);
        type = Type.GETLOBBY;
    }
}