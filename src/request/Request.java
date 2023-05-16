package request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.net.InetAddress;

@JsonPropertyOrder({"type", "request_type", "sender_lobby"})
public abstract class Request extends Message {
    @JsonProperty("request_type")
    public RequestType requestType;
    @JsonProperty("sender_lobby")
    public String lobbyName;


    Request() {
        this(null);
    }

    Request(@JsonProperty("lobby_name") String lobbyName) {
        type = MessageType.REQUEST;
        this.lobbyName = lobbyName;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }
}