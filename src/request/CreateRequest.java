package request;

public class CreateRequest extends Request {
    public CreateRequest(String lobbyName){
        super(lobbyName);
        requestType = RequestType.CREATE;
    }

    public CreateRequest() {
        requestType = RequestType.CREATE;
    }
}