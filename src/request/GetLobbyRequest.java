package request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;

public class GetLobbyRequest extends Request {
    public GetLobbyRequest() {
        super();
        requestType = RequestType.GETLOBBY;
    }
}