import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

public class Server {
    public ServerSocketChannel serverSocket = ServerSocketChannel.open();
    Selector selector;
    static final JsonMapper mapper = new JsonMapper();
    HashMap<String, Lobby> lobbies = new HashMap<>();

    Server(String address, int port) throws IOException {
        selector = Selector.open();
        serverSocket.configureBlocking(false);
        serverSocket.bind(new InetSocketAddress(address, port));
        serverSocket.register(selector, SelectionKey.OP_ACCEPT);
    }

    Server(int port) throws IOException {
        this("127.0.0.1", port);
    }

    Server() throws IOException {
        this("127.0.0.1", 8888);
    }

    public void run() throws IOException {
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
        try {
            if (client.read(buffer) == -1) {
                client.close(); // Se ritorna -1 significa che il socket è andato
                return;
            }
        } catch (IOException e) {
            System.err.println("Couldn't read from socket");
            client.close();
            return;
        }
        buffer.flip();
        String requestString = new String(buffer.array()).trim();
        JsonNode jsonRequest = null;
        try {
            jsonRequest = mapper.readTree(requestString);
        } catch (JsonParseException e) {
            System.err.println("Couldn't process json");
        }
        if (jsonRequest == null || jsonRequest.get("type") == null) {
            client.write(ByteBuffer.wrap("Invalid request".getBytes()));
            return;
        }
        Request request = MessageFactory.getRequest(jsonRequest);
        String response = handleRequest(request, client.socket().getInetAddress());
        if (response != null)
            client.write(ByteBuffer.wrap(response.getBytes()));
        else
            client.write(ByteBuffer.wrap("done".getBytes()));
        buffer.clear();
    }

    private String handleRequest(Request request, InetAddress senderAddress) {
        if (request instanceof CreateRequest) {
            return handleRequest((CreateRequest) request);
        } else if (request instanceof JoinRequest) {
            return handleRequest((JoinRequest) request, senderAddress);
        } else if (request instanceof GetLobbyRequest) {
            return handleRequest((GetLobbyRequest) request);
        } else if (request instanceof GetPlayersRequest) {
            return handleRequest((GetPlayersRequest) request);
        }
        return null;
    }

    private String handleRequest(CreateRequest request) {
        Lobby lobby = new Lobby(request.lobbyName, request.password);
        lobbies.put(request.lobbyName, lobby);
        return null;
    }

    private String handleRequest(JoinRequest request, InetAddress senderAddress) {
        Lobby lobby = lobbies.get(request.lobbyName);
        try {
            if (lobby.hasPassword() && request.password.trim().equals(lobby.password.trim()))
                return mapper.writeValueAsString(new Failure("Password non corrisponde"));

            String playerName = String.format("user%d", lobby.getPlayerCount());
            lobby.addPlayer(playerName, senderAddress);
            return mapper.writeValueAsString(new Success(String.format("%s si è unito correttamente", playerName)));
        } catch (JsonProcessingException e) {
            System.err.println("Something went horribly wrong");
            e.printStackTrace();
        }
        return null;
    }

    private String handleRequest(GetLobbyRequest getLobbyRequest) {
        String json = null;
        try {
            json = mapper.writeValueAsString(getLobbies());
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't process lobbies");
        }
        return json;
    }

    private String handleRequest(GetPlayersRequest getPlayersRequest) {
        String json = null;
        try {
            ArrayList<String[]> players = getPlayers(getPlayersRequest.lobbyName);
            if (players == null) json = mapper.writeValueAsString(new Failure("Lobby not found"));
            else json = mapper.writeValueAsString(players);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't process lobbies");
        }
        return json;
    }

    private ArrayList<String[]> getLobbies() {
        return lobbies.values().stream().map(lobby -> new String[]{lobby.name, lobby.password}).collect(Collectors.toCollection(ArrayList::new));
    }

    private ArrayList<String[]> getPlayers(String lobby) {
        Lobby chosenLobby = lobbies.get(lobby);
        if (chosenLobby == null) return null;
        ArrayList<String[]> players = new ArrayList<>();
        for (Player player : chosenLobby.players) {
            players.add(new String[]{player.username, player.address.toString(), (player.admin)? "admin" : null});
        }
        return players;
    }

    public static void main(String[] args) throws IOException {
        Server server = new Server();
        server.run();
    }
}