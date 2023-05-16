package request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateRequest extends Request {
    public CreateRequest(String lobbyName){
        super(lobbyName);
        requestType = RequestType.CREATE;
    }

    public CreateRequest() {
        requestType = RequestType.CREATE;
    }
}