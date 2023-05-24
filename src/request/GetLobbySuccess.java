package request;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import server.Lobby;

import java.util.ArrayList;

public class GetLobbySuccess extends Success {
    ArrayList<Lobby> lobbies;
    public GetLobbySuccess() {
    }

    public GetLobbySuccess(String message) {
        super(message);
    }

    public ArrayList<Lobby> getLobbies() {
        return lobbies;
    }

    public void setLobbies(ArrayList<Lobby> lobbies) {
        this.lobbies = lobbies;
    }

    public static void main(String[] args) throws JsonProcessingException {
        GetLobbySuccess success = new GetLobbySuccess("ciao");
        GetLobbyRequest request = new GetLobbyRequest();
        String success_string = new JsonMapper().writeValueAsString(success);
        String request_string = new JsonMapper().writeValueAsString(request);
        System.out.println(success_string);
        System.out.println(request_string);
        Message message1 = MessageFactory.getMessage(success_string);
        Message message2 = MessageFactory.getMessage(request_string);
        System.out.println(message1.getClass().getSimpleName());
        System.out.println(message2.getClass().getSimpleName());
    }
}