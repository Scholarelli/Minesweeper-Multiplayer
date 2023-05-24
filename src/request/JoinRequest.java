package request;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class JoinRequest extends Request {
    @JsonProperty("password")
    public String password;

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
    }

    public JoinRequest() {
        super();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}