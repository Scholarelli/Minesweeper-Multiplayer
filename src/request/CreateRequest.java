package request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateRequest extends Request {
    @JsonProperty("password")
    public String password;
    public CreateRequest(String lobbyName){
        this(lobbyName, null);
    }

    public CreateRequest(String lobbyName, String password) {
        super(lobbyName);
        this.password = password;
    }

    public CreateRequest() {
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}