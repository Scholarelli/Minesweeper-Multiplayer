package request;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Optional;

public class JoinRequest extends Request {
    @JsonProperty("password")
    String password;

    public JoinRequest(
            @JsonProperty("sender_lobby") String lobbyName){
        this(lobbyName, null);
    }

    @JsonCreator
    public JoinRequest(
            @JsonProperty("sender_lobby") String lobbyName,
            @JsonProperty("password") String password) {
        super(lobbyName);
        this.password = password;
        requestType = RequestType.JOIN;
    }

    public JoinRequest() {
        super();
        requestType = RequestType.JOIN;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}