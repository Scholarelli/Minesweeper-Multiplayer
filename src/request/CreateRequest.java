package request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.InetAddress;

public class CreateRequest extends Request{
    @JsonCreator
    public CreateRequest(
            @JsonProperty("sender_lobby") String lobbyName){
        super(lobbyName);
        type = Type.CREATE;
    }
}