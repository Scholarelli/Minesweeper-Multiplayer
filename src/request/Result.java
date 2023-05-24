package request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonSubTypes({
        @JsonSubTypes.Type(value = Success.class, name = "success"),
        @JsonSubTypes.Type(value = Failure.class, name = "failure"),
        @JsonSubTypes.Type(value = GetLobbySuccess.class, name = "get_lobby_success"),
        @JsonSubTypes.Type(value = JoinSuccess.class, name = "join_success"),
        @JsonSubTypes.Type(value = CreateSuccess.class, name = "create_success"),
        @JsonSubTypes.Type(value = SyncPlayersSuccess.class, name = "sync_players")
})
public abstract class Result extends Message {
    public String message;

    Result() {
        this(null);
    }
    Result(String message) {
        super();
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}