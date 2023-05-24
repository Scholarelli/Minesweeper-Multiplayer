package request;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

public class Success extends Result {
    public Success() {
        super();
    }
    public Success(String message) {
        super(message);
    }

    public static void main(String[] args) throws JsonProcessingException {
        Success success = new Success("ciao");
        String ciao = new JsonMapper().writeValueAsString(success);
        System.out.println(ciao);
        MessageFactory.getMessage(ciao);
    }
}