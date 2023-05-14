package request;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;
import java.util.Optional;

public class JoinRequest extends Request {
    Optional<String> password;

    public JoinRequest(
            @JsonProperty("sender_lobby") String lobbyName){
        super(lobbyName);
        type = Type.JOIN;
        password = Optional.empty();
    }

    public JoinRequest(
            @JsonProperty("sender_lobby") String lobbyName,
            String password) {
        super(lobbyName);
        type = Type.JOIN;
        this.password = Optional.ofNullable(password);
    }
}