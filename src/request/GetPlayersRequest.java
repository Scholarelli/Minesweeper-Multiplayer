package request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetPlayersRequest extends Request {
    public GetPlayersRequest(@JsonProperty("sender_lobby") String lobbyName) {
        super(lobbyName);
        this.requestType = RequestType.GETPLAYERS;
    }

}