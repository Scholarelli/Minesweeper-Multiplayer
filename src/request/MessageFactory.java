package request;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

public class MessageFactory {
    public static Message getMessage(JsonNode node) throws JsonProcessingException {
        String type;
        try {
            type = node.get("type").asText().toLowerCase();
        } catch (NullPointerException e) {
            return null;
        }
        switch (type) {
            case "request":
                return getRequest(node);
            case "result":
                return getResult(node);
            default:
                return null;
        }
    }
    public static Result getResult(JsonNode node) throws JsonProcessingException {
        String type;
        try {
            type = node.get("result_type").asText().toLowerCase();
        } catch (NullPointerException e) {
            return null;
        }
        JsonMapper mapper = new JsonMapper();
        switch (type) {
            case "success":
                return mapper.treeToValue(node, Success.class);
            case "failure":
                return mapper.treeToValue(node, Failure.class);
            default:
                return null;
        }
    }

    public static Request getRequest(JsonNode node) throws JsonProcessingException {
        String type;
        try {
            type = node.get("request_type").asText().toLowerCase();
        } catch (NullPointerException e) {
            return null;
        }
        JsonMapper mapper = new JsonMapper();
        switch (type) {
            case "create": {
                return mapper.treeToValue(node, CreateRequest.class);
            }
            case "join": {
                return mapper.treeToValue(node, JoinRequest.class);
            }
            case "getlobby": {
                return mapper.treeToValue(node, GetLobbyRequest.class);
            }
            case "getplayers": {
                return mapper.treeToValue(node, GetPlayersRequest.class);
            }
            case "leave": {
                return mapper.treeToValue(node, LeaveRequest.class);
            }
            case "kick": {
                return mapper.treeToValue(node, KickRequest.class);
            }
            case "sync": {
                return mapper.treeToValue(node, SyncRequest.class);
            }
            default:
                return null;
        }
    }

    public static void main(String[] args) throws JsonProcessingException {
        PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder().allowIfSubType("request.Message").build();
        JsonMapper mapper = new JsonMapper();
        System.out.println(mapper.writeValueAsString(new GetLobbyRequest()));
    }
}