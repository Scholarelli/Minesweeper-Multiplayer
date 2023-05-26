package request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonSubTypes({
        @JsonSubTypes.Type(value = CreateRequest.class, name = "create_request"),
        @JsonSubTypes.Type(value = GetLobbyRequest.class, name = "get_lobby_request"),
        @JsonSubTypes.Type(value = GetPlayersRequest.class, name = "get_players_request"),
        @JsonSubTypes.Type(value = JoinRequest.class, name = "join_request"),
        @JsonSubTypes.Type(value = KickRequest.class, name = "kick_request"),
        @JsonSubTypes.Type(value = LeaveRequest.class, name = "leave_request"),
        @JsonSubTypes.Type(value = UpdateCellsRequest.class, name = "update_request"),
        @JsonSubTypes.Type(value = InitializeFieldRequest.class, name = "initialize_field")
})
@JsonPropertyOrder({"message_kind", "sender_lobby"})
public abstract class Request extends Message {
    @JsonProperty("sender_lobby")
    public String lobbyName;


    Request() {
        this(null);
    }

    Request(@JsonProperty("lobby_name") String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }
}