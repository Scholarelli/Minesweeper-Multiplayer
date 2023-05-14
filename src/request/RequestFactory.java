package request;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.net.InetAddress;

public class RequestFactory {

    public static Request getRequest(JsonNode node, InetAddress senderAddress) throws JsonProcessingException {
        if(node.get("type") == null) return null;
        String type = node.get("type").asText().toLowerCase();
        JsonMapper mapper = new JsonMapper();
        switch (type) {
            case "create": {
                CreateRequest request = mapper.treeToValue(node, CreateRequest.class);
                request.setAddress(senderAddress);
                return  request;
            }
            case "join": {
                JoinRequest request = mapper.treeToValue(node, JoinRequest.class);
                request.setAddress(senderAddress);
                return  request;
            }
        }
        return null;
    }
}