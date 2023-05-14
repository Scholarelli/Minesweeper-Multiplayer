package request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.net.InetAddress;

enum Type {
    CREATE,
    GETLOBBY,
    JOIN,
    KICK,
    LEAVE,
    SYNC,
}
@JsonPropertyOrder({"type", "sender_address", "sender_lobby"})
public abstract class Request {
    public Type type;
    @JsonIgnore
    public InetAddress senderAddress;
    @JsonProperty("sender_lobby")
    public String lobbyName;

    public void setAddress(InetAddress address) {
        this.senderAddress = address;
    }
    Request(String lobbyName) {
        this.lobbyName = lobbyName;
    }
    Request(String lobbyName, InetAddress address) {
        this.lobbyName = lobbyName;
        this.senderAddress = address;
    }
}