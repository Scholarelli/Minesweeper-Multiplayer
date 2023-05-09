import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class JoinRequestTest {
    ObjectMapper objectMapper = new ObjectMapper();
    @Test
    public void test() throws JsonProcessingException {
        JoinRequest joinRequest = new JoinRequest("lobby1", new InetSocketAddress("192.168.0.1", 10).getAddress());
        System.out.println(objectMapper.writeValueAsString(joinRequest));
    }
}