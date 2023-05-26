package server;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

public class Server {
    public ServerSocketChannel serverSocket = ServerSocketChannel.open();
    Selector selector;
    static final JsonMapper mapper = new JsonMapper();
    HashMap<String, Lobby> lobbies = new HashMap<>();
    HashMap<InetSocketAddress, Lobby> joinedPlayers = new HashMap<>();

    Server(String address, int port) throws IOException {
        selector = Selector.open();
        serverSocket.configureBlocking(false);
        serverSocket.bind(new InetSocketAddress(address, port));
        serverSocket.register(selector, SelectionKey.OP_ACCEPT);
    }

    Server(int port) throws IOException {
        this("0.0.0.0", port);
    }

    Server() throws IOException {
        this("0.0.0.0", 8888);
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

    private void sendMessage(SocketChannel socketChannel, String message) throws IOException {
        socketChannel.write(ByteBuffer.wrap(message.getBytes()));
    }

    public void addChannel(Selector selector, ServerSocketChannel serverSocket) throws IOException {
        System.out.println("Added something");
        SocketChannel client = serverSocket.accept();
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ);
    }


    public void reply(SocketChannel client, ServerSocketChannel serverSocket) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(25000);
        try {
            if (client.read(buffer) == -1) {
                InetSocketAddress brokenAddress = (InetSocketAddress) client.getRemoteAddress();
                if (joinedPlayers.containsKey(brokenAddress)) {
                    Lobby lobby = joinedPlayers.get(brokenAddress);
                    lobby.removePlayer(brokenAddress);
                    if (lobby.isEmpty()) lobbies.remove(lobby.name);
                    sendToAllOtherPlayers(lobby, mapper.writeValueAsString(new SyncPlayersSuccess("Giocatore uscito", getPlayers(lobby.name))), brokenAddress);
                    joinedPlayers.remove(brokenAddress);
                }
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
        if (requestString.equals("ping")) {
            client.write(ByteBuffer.wrap("pong".getBytes()));
            return;
        }
        Request request = null;
        try {
            request = (Request) MessageFactory.getMessage(requestString);
        } catch (JsonParseException e) {
            System.err.println("Couldn't process json");
        }
        String response = handleRequest(request, client);
        if (response != null)
            client.write(ByteBuffer.wrap(response.getBytes()));
        else
            client.write(ByteBuffer.wrap("done".getBytes()));
        buffer.clear();
    }

    private String handleRequest(Request request, SocketChannel client) throws IOException {
        if (request instanceof CreateRequest) {
            return handleRequest((CreateRequest) request);
        } else if (request instanceof JoinRequest) {
            return handleRequest((JoinRequest) request, client);
        } else if (request instanceof GetLobbyRequest) {
            return handleRequest((GetLobbyRequest) request);
        } else if (request instanceof GetPlayersRequest) {
            return handleRequest((GetPlayersRequest) request);
        } else if (request instanceof LeaveRequest) {
            return handleRequest((LeaveRequest) request, (InetSocketAddress) client.getRemoteAddress());
        } else if (request instanceof UpdateCellsRequest) {
            return handleRequest((UpdateCellsRequest) request, client);
        } else if (request instanceof InitializeFieldRequest) {
            return handleRequest((InitializeFieldRequest) request, (InetSocketAddress) client.getRemoteAddress());
        }
        return null;
    }

    private String handleRequest(CreateRequest request) {
        try {
            if (lobbies.containsKey(request.lobbyName))
                return mapper.writeValueAsString(new Failure("Lobby già esistente"));
            Lobby lobby = new Lobby(request.lobbyName, request.password);
            lobbies.put(request.lobbyName, lobby);
            CreateSuccess createSuccess = new CreateSuccess("Lobby creata", lobby.name, lobby.password);
            return mapper.writeValueAsString(createSuccess);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private void notifyLobby(Lobby lobby) {
        for (Player player : lobby.players.values()) {
            SocketChannel socketChannel = player.socket;
            String response = jsonise(new Success("Lobby has changed"));
            try {
                socketChannel.write(ByteBuffer.wrap(response.getBytes()));
            } catch (IOException e) {
                System.err.println("What are you doing here");
            }
        }
    }

    private <T> String jsonise(T message) {
        String response = null;
        try {
            response = mapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't json");
        }
        return response;
    }

    private String handleRequest(JoinRequest request, SocketChannel client) {
        Lobby lobby = lobbies.get(request.lobbyName);
        try {
            if (lobby == null) return mapper.writeValueAsString(new Failure("Impossibile trovare lobby"));
            if (lobby.hasPassword() && !request.password.equals(lobby.password))
                return mapper.writeValueAsString(new Failure("Password non corrisponde"));
            String playerName = String.format("user%d", lobby.getPlayerCount());
            InetSocketAddress senderAddress = (InetSocketAddress) client.getRemoteAddress();
            Player player = lobby.addPlayer(playerName, senderAddress, client);
            ArrayList<Player> players = lobby.players.values().stream().sorted(Comparator.comparing(player1 -> player1.username)).collect(Collectors.toCollection(ArrayList::new));
            joinedPlayers.put(senderAddress, lobby);
            JoinSuccess joinSuccess = new JoinSuccess("Unito correttamente", player);
            joinSuccess.setLobbyName(request.lobbyName);
            SyncPlayersSuccess syncPlayersSuccess = new SyncPlayersSuccess("Nuovo giocatore entrato", players);
            joinSuccess.setPlayers(players);
            sendToAllOtherPlayers(lobby, mapper.writeValueAsString(syncPlayersSuccess), client.getRemoteAddress());
            return mapper.writeValueAsString(joinSuccess);
        } catch (JsonProcessingException e) {
            System.err.println("Something went horribly wrong");
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private String handleRequest(GetLobbyRequest getLobbyRequest) {
        String json = null;
        try {
            GetLobbySuccess getLobbySuccess = new GetLobbySuccess();
            getLobbySuccess.setLobbies(getLobbies());
            json = mapper.writeValueAsString(getLobbySuccess);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't process lobbies");
        }
        return json;
    }

    private String handleRequest(GetPlayersRequest getPlayersRequest) {
        String json = null;
        try {
            ArrayList<Player> players = getPlayers(getPlayersRequest.lobbyName);
            if (players == null) json = mapper.writeValueAsString(new Failure("Lobby not found"));
            else json = mapper.writeValueAsString(players);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't process lobbies");
        }
        return json;
    }

    private String handleRequest(LeaveRequest request, InetSocketAddress senderAddress) {
        String json = null;
        try {
            Lobby lobby = lobbies.get(request.lobbyName);
            Player newAdmin = lobby.removePlayer(senderAddress);
            if (lobby.isEmpty()) lobbies.remove(lobby.name);
            SyncPlayersSuccess syncPlayersSuccess = new SyncPlayersSuccess("Nuovo giocatore entrato", new ArrayList<>(lobby.players.values()));
            sendToAllOtherPlayers(lobby, mapper.writeValueAsString(syncPlayersSuccess), senderAddress);
            json = mapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            System.err.println("Something strange happened");
        } catch (NullPointerException e) {
            System.err.println("Lobby non esiste");
        }
        return json;
    }

    private String handleRequest(UpdateCellsRequest cellsRequest, SocketChannel socketAddress) throws JsonProcessingException {
        String json = null;
        try {
            Lobby lobby = lobbies.get(cellsRequest.lobbyName);
            if (lobby == null) return mapper.writeValueAsString(new Failure("Lobby does not exist"));
            String request = mapper.writeValueAsString(cellsRequest);
            sendToAllOtherPlayers(lobby, request, socketAddress.getRemoteAddress());
            json = mapper.writeValueAsString(new Success("Successful synchronization"));
        } catch (IOException e) {

        }
        return json;
    }

    private String handleRequest(InitializeFieldRequest initializeFieldRequest, InetSocketAddress socketAddress) {
        System.out.println("Initializing");
        String json = null;
        try {
            Lobby lobby = lobbies.get(initializeFieldRequest.lobbyName);
            if (lobby == null) return mapper.writeValueAsString(new Failure("Lobby does not exist"));
            initializeFieldRequest.players = lobby.players.values().stream().sorted(Comparator.comparing(player -> player.username)).collect(Collectors.toCollection(ArrayList::new));
            String request = mapper.writeValueAsString(initializeFieldRequest);
            sendToAllOtherPlayers(lobby, request, socketAddress);
            lobby.discoverable = false;
            json = mapper.writeValueAsString(new Success("Initialized"));
        } catch (IOException e) {

        }
        return json;
    }


    private void sendToAllOtherPlayers(Lobby lobby, String request, SocketAddress socketAddress) {
        lobby
                .players
                .values()
                .stream()
                .filter(player -> !player.address.equals(socketAddress))
                .map(player -> player.socket).forEach(socket -> {
                    try {
                        sendMessage(socket, request);
                    } catch (IOException ignored) {
                    }
                });
    }

    private void sendToAllPlayers(Lobby lobby, String request) {
        for (Player player : lobby.players.values()) {
            try {
                sendMessage(player.socket, request);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private ArrayList<Lobby> getLobbies() {
        return lobbies.values().stream().filter(lobby -> lobby.discoverable).collect(Collectors.toCollection(ArrayList::new));
    }

    private ArrayList<Player> getPlayers(String lobby) {
        Lobby chosenLobby = lobbies.get(lobby);
        if (chosenLobby == null) return null;
        return chosenLobby.players.values().stream().sorted(Comparator.comparing(player -> player.username)).collect(Collectors.toCollection(ArrayList::new));
    }

    public static void main(String[] args) throws IOException {
        Server server = new Server();
        server.run();
    }
}