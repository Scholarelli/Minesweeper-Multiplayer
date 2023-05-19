package Client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ServerCommunicator {
    InetSocketAddress serverAddress;
    SocketChannel socketChannel;
    JsonMapper objectMapper = new JsonMapper();
    public String joinedLobby = null;
    public String username = null;
    public boolean admin = false;
    private InitializeFieldRequest initializeFieldRequest;

    ServerCommunicator() {
    }

    ServerCommunicator(InetSocketAddress socketAddress) {
        this.serverAddress = socketAddress;
    }

    ServerCommunicator(String ipAddress, int port) {
        this(new InetSocketAddress(ipAddress, port));
    }

    public void connect(InetSocketAddress socketAddress) throws IOException {
        this.serverAddress = socketAddress;
        this.socketChannel = SocketChannel.open(this.serverAddress);
        socketChannel.configureBlocking(false);
    }

    public void connect() throws IOException {
        this.socketChannel = SocketChannel.open(this.serverAddress);
        socketChannel.configureBlocking(false);
    }

    public void connect(String ipAddress, int port) throws IOException {
        connect(new InetSocketAddress(ipAddress, port));
    }

    public void changeIP(String IPAddress, int port) throws IOException, ClosedChannelException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public void changeIP(InetSocketAddress newIP) throws IOException, ClosedChannelException {
        serverAddress = newIP;
        if (socketChannel != null) {
            socketChannel.close();
        }
        socketChannel = SocketChannel.open(serverAddress);
    }

    private static String getString(ByteBuffer buffer) {
        return new String(buffer.array()).trim();
    }

    private String sendMessage(byte[] message) {
        String response = null;
        try {
            socketChannel.write(ByteBuffer.wrap(message));
            response = getMessage();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return response;
    }

    private String sendMessage(String message) {
        return sendMessage(message.getBytes());
    }

    public String getMessageAsync() {
        ByteBuffer buffer = ByteBuffer.allocate(25000);
        String response = null;
        try {
            socketChannel.read(buffer);
            response = getString(buffer);
        } catch (ClosedByInterruptException e) {
            System.err.println("Task interrotta");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            return null;
        }
        return response;
    }
    public String getMessage() {
        ByteBuffer buffer = ByteBuffer.allocate(25000);
        String response = null;
        try {
            while(socketChannel.read(buffer) == 0);
            response = getString(buffer);
        } catch (ClosedByInterruptException e) {
            System.err.println("Task interrotta");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            return null;
        }
        return response;
    }

    private <T> T getValue(String json, final TypeReference<T> type) throws JsonProcessingException {
        T parsed = null;
        try {
            parsed = objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            System.err.printf("Couldn't parse %s %n", json);
        }
        return parsed;
    }

    public Result createLobby(String lobbyName, String password) {
        CreateRequest createRequest = new CreateRequest(lobbyName, password);
        try {
            String jsonRequest = objectMapper.writeValueAsString(createRequest);
            String response = sendMessage(jsonRequest);
            return MessageFactory.getResult(objectMapper.readTree(response));
        } catch (JsonProcessingException e) {
            return new Failure();
        }
    }

    public Result joinLobby(String lobbyName, String password) {
        JoinRequest joinRequest = new JoinRequest(lobbyName);
        try {
            String jsonRequest = objectMapper.writeValueAsString(joinRequest);
            String response = sendMessage(jsonRequest);
            Result result = MessageFactory.getResult(objectMapper.readTree(response));
            if (result instanceof Success) {
                joinedLobby = lobbyName;
                username = result.message.split(" ")[0];
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Failure("Impossibile unirsi");
    }

    public void leaveLobby() {
        if (this.joinedLobby == null) return;
        LeaveRequest leaveRequest = new LeaveRequest(this.joinedLobby);
        try {
            String response = objectMapper.writeValueAsString(leaveRequest);
            sendMessage(response);
            this.joinedLobby = null;
            this.username = null;
            this.admin = false;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public Result joinLobby(String lobbyName) {
        return joinLobby(lobbyName, null);
    }

    public ArrayList<String[]> getLobbies() {
        GetLobbyRequest getLobbyRequest = new GetLobbyRequest();
        try {

            String jsonRequest = objectMapper.writeValueAsString(getLobbyRequest);
            // Per deserializzare a liste è necessario usare TypeReference per motivi di Type Erasure
            ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>() {
            });
            return response;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<String[]> getPlayers() {
        if (joinedLobby == null) return null;
        GetPlayersRequest getPlayersRequest = new GetPlayersRequest(joinedLobby);
        try {
            String jsonRequest = objectMapper.writeValueAsString(getPlayersRequest);
            ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>() {
            });
            return response;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<String> getTurns() {
        ArrayList<String[]> players = getPlayers();
        return players.stream().map(player -> player[0]).collect(Collectors.toCollection(ArrayList::new));
    }


    private ArrayList<String> jsoniseCells(ArrayList<Cella> cells) {
        ArrayList<String> jsonised = cells.stream().map(cella -> {
            try {
                return objectMapper.writeValueAsString(cella);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toCollection(ArrayList::new));

        return jsonised;
    }

    protected static ArrayList<Cella> deserializeCells(ArrayList<String> cells) {
        JsonMapper objectMapper = new JsonMapper();
        ArrayList<Cella> deserialized = cells.stream().map(cella -> {
            try {
                return objectMapper.readValue(cella, Cella.class);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                return null;
            }
        }).collect(Collectors.toCollection(ArrayList::new));
        return deserialized;
    }

    public void syncPlayers(ArrayList<Cella> cells) {
        if (joinedLobby == null) return;
        ArrayList<String> jsonised = jsoniseCells(cells);
        UpdateCellsRequest updateCellsRequest = new UpdateCellsRequest(this.joinedLobby, jsonised);
        try {
            String request = objectMapper.writeValueAsString(updateCellsRequest);
            System.out.println(request);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't parse");
        }
    }

    public void initializePlayers(ArrayList<ArrayList<Cella>> campo, int bombs) {
        if (joinedLobby == null) return;
        ArrayList<ArrayList<String>> jsonisedCampo = campo
                .stream().map(this::jsoniseCells)
                .collect(Collectors.toCollection(ArrayList::new));
        InitializeFieldRequest initializeFieldRequest = new InitializeFieldRequest
                (this.joinedLobby, campo.size(), campo.get(0).size(), bombs, jsonisedCampo);
        try {
            String request = objectMapper.writeValueAsString(initializeFieldRequest);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            System.err.println("Couldn't parse");
        }
    }

    public void initializePlayers(Cella[][] campo, int bombs) {
        ArrayList<ArrayList<Cella>> campoArrayList = new ArrayList<>();
        for (Cella[] row : campo) {
            campoArrayList.add(new ArrayList<>(Arrays.asList(row)));
        }
        initializePlayers(campoArrayList, bombs);
    }

    public boolean isConnected() {
        if (socketChannel == null) return false;
        return socketChannel.isConnected();
    }

    public InitializeFieldRequest getInitializeFieldRequest() {
        return initializeFieldRequest;
    }

    public void setInitializeFieldRequest(InitializeFieldRequest initializeFieldRequest) {
        this.initializeFieldRequest = initializeFieldRequest;
    }
}