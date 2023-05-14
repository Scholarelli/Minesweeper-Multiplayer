import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import javax.swing.tree.TreeNode;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

public class Server {
    public ServerSocketChannel serverSocket = ServerSocketChannel.open();
    Selector selector;
    static final JsonMapper mapper = new JsonMapper();
    HashMap<String, Lobby> lobbies = new HashMap<>();

    Server(String address, int port) throws IOException {
    }

    Server(int port) throws IOException {
        new Server("127.0.0.1", port);
    }

    Server() throws IOException {
        new Server("127.0.0.1", 8888);
    }

    public void run() throws IOException {
        selector = Selector.open();
        serverSocket.configureBlocking(false);
        serverSocket.bind(new InetSocketAddress("127.0.0.1", 8888));
        serverSocket.register(selector, SelectionKey.OP_ACCEPT);
        while (true) {
            selector.select();
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            for (SelectionKey key : selectedKeys) {
                if (!key.isValid()) continue;
                if (key.isAcceptable()) addChannel(selector, serverSocket);
                else if (key.isReadable()) reply((SocketChannel) key.channel(), serverSocket);
            }
            selectedKeys.clear();
        }
    }

    public void addChannel(Selector selector, ServerSocketChannel serverSocket) throws IOException {
        System.out.println("Added something");
        SocketChannel client = serverSocket.accept();
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ);
    }

    public void reply(SocketChannel client, ServerSocketChannel serverSocket) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(4096);
        if (client.read(buffer) == -1) {
            client.close(); // Se ritorna -1 significa che il socket è andato
            return;
        }
        buffer.flip();
        String request = new String(buffer.array()).trim();
        JsonNode jsonRequest = null;
        try {
            jsonRequest = mapper.readTree(request);
        } catch (JsonParseException e) {
            System.err.println("Couldn't process json");
        }
        if(jsonRequest == null || jsonRequest.get("type") == null) {
            client.write(ByteBuffer.wrap("Invalid request".getBytes()));
            return;
        }
        else
            handleRequest(request, jsonRequest);
        buffer.clear();
    }

    private void handleRequest(String jsonString, JsonNode jsonRequest) throws JsonProcessingException {
        switch (jsonRequest.get("type").asText().toLowerCase()) {
            case "create":
                handleCreateRequest(mapper.readValue(jsonString, CreateRequest.class));
                break;
            case "join":
                break;
            case "leave":
                break;
        }
    }

    private void handleCreateRequest(CreateRequest request) {
        Lobby lobby = new Lobby(request.lobbyName);
        lobbies.put(request.lobbyName, lobby);
    }

    public static void main(String[] args) throws IOException {
        Server server = new Server();
        server.run();
    }
}