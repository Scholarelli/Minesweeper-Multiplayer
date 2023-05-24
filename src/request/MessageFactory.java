package request;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

import java.util.ArrayList;
import java.util.Arrays;

public class MessageFactory {
    public static Message getMessage(String response) throws JsonProcessingException {
        JsonMapper mapper = new JsonMapper();
        return mapper.readValue(response, Message.class);
    }
}