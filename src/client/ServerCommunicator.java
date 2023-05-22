package client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.SocketChannel;
import java.nio.channels.UnresolvedAddressException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

public class ServerCommunicator {
    public String joinedLobby = null;
    public String username = null;
    public boolean admin = false;
    InetSocketAddress serverAddress;
    SocketChannel socketChannel;
    private InitializeFieldRequest initializeFieldRequest;
    private JsonMapper objectMapper = new JsonMapper();


    ServerCommunicator() {
        this(null);
    }

    ServerCommunicator(InetSocketAddress socketAddress) {
        this.serverAddress = socketAddress;
    }

    ServerCommunicator(String ipAddress, int port) {
        this(new InetSocketAddress(ipAddress, port));
    }

    public void connect(InetSocketAddress socketAddress) throws ServerException {
        this.serverAddress = socketAddress;
        connect();
    }

    public void connect() throws ServerException {
        try {
            this.socketChannel = SocketChannel.open(this.serverAddress);
        } catch (IOException e) {
            throw new ServerException(e.getMessage());
        } catch (UnresolvedAddressException e) {
            throw new ServerException("Indirizzo invalido");
        } catch (NullPointerException e) {
            throw new ServerException("Indirizzo Server non definito");
        }
    }

    public void connect(String ipAddress, int port) throws ServerException {
        connect(new InetSocketAddress(ipAddress, port));
    }

    public void changeIP(String IPAddress, int port) throws ServerException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public void changeIP(InetSocketAddress newIP) throws ServerException {
        this.serverAddress = newIP;
        try {
            if (this.socketChannel != null)
                this.socketChannel.close();
        } catch (IOException e) {
            throw new ServerException("Couldn't close socket");
        }
    }

    private static String getString(ByteBuffer buffer) {
        return new String(buffer.array()).trim();
    }

    private String sendMessage(byte[] message) throws ServerException {
        String response = null;
        try {
            socketChannel.write(ByteBuffer.wrap(message));
            response = getMessage();
        } catch (SocketException e) {
            throw new ServerException("Il server socket è morto: " + e.getMessage());
        } catch (IOException e) {
            throw new ServerException(e.getMessage());
        }
        return response;
    }

    private String sendMessage(String message) throws ServerException {
        return sendMessage(message.getBytes());
    }

    public String getMessage() throws ServerException {
        ByteBuffer buffer = ByteBuffer.allocate(25000);
        String response = null;
        try {
            socketChannel.read(buffer);
            response = getString(buffer);
        } catch (ClosedByInterruptException e) {
            System.err.println("Task interrotta");
        } catch (IOException e) {
            throw new ServerException(e.getMessage());
        }
        return response;
    }

    private <T> T getValue(String json, final TypeReference<T> type) throws JsonProcessingException  {
        T parsed = null;
        try {
            parsed = objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            System.err.printf("Couldn't parse %s %n", json);
            e.printStackTrace();
        }
        return parsed;
    }

    public Result createLobby(String lobbyName, String password) throws ServerException {
        CreateRequest createRequest = new CreateRequest(lobbyName, password);
        try {
            String jsonRequest = objectMapper.writeValueAsString(createRequest);
            String response = sendMessage(jsonRequest);
            return MessageFactory.getResult(objectMapper.readTree(response));
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }

    public Success joinLobby(String lobbyName, String password) throws ServerException {
        JoinRequest joinRequest = new JoinRequest(lobbyName, password);
        try {
            String serializedRequest = objectMapper.writeValueAsString(joinRequest);
            String response = sendMessage(serializedRequest);
            Result result = MessageFactory.getResult(objectMapper.readTree(response));
            if (result instanceof Failure) throw new ServerException(result.getMessage());
            joinedLobby = lobbyName;
            username = result.message.split(" ")[0];
            return (Success) result;
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }

    public Success joinLobby(String lobbyName) throws ServerException {
        return joinLobby(lobbyName, null);
    }

    public void leaveLobby() throws ServerException {
        if (this.joinedLobby == null) return;
        LeaveRequest leaveRequest = new LeaveRequest(this.joinedLobby);
        try {
            String response = objectMapper.writeValueAsString(leaveRequest);
            sendMessage(response);
            this.joinedLobby = null;
            this.username = null;
            this.admin = false;
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }

    public void disconnect() throws ServerException {
        if(!isConnected()) return;
        changeIP(null);
        socketChannel = null;
    }


    public ArrayList<String[]> getLobbies() throws ServerException {
        GetLobbyRequest getLobbyRequest = new GetLobbyRequest();
        try {
            String jsonRequest = objectMapper.writeValueAsString(getLobbyRequest);
            // Per deserializzare le liste è necessario usare TypeReference per motivi di Type Erasure
            ArrayList<String[]> response = getValue(sendMessage(jsonRequest),
                    new TypeReference<ArrayList<String[]>>() {
                    });
            return response;
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

    public ArrayList<String[]> getPlayers() throws ServerException {
        if (joinedLobby == null) throw new ServerException("Non sei in nessuna Lobby");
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

    public ArrayList<String> getTurns() throws ServerException {
        ArrayList<String[]> players = getPlayers();
        return players.stream().map(player -> player[0]).collect(Collectors.toCollection(ArrayList::new));
    }


    private ArrayList<String> jsoniseCells(ArrayList<Cella> cells) {
        ArrayList<String> jsonised = cells.stream().map(cella -> {
            try {
                return objectMapper.writeValueAsString(cella);
            } catch (JsonProcessingException e) {
                return null;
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
                return null;
            }
        }).collect(Collectors.toCollection(ArrayList::new));
        return deserialized;
    }

    public void syncPlayers(ArrayList<Cella> cells) throws ServerException {
        if (joinedLobby == null) return;
        ArrayList<String> jsonised = jsoniseCells(cells);
        UpdateCellsRequest updateCellsRequest = new UpdateCellsRequest(this.joinedLobby, jsonised);
        try {
            String request = objectMapper.writeValueAsString(updateCellsRequest);
            System.out.println(request);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

    public void initializePlayers(ArrayList<ArrayList<Cella>> campo, int bombs) throws ServerException {
        if (joinedLobby == null) return;
        ArrayList<ArrayList<String>> serializedCampo = campo
                .stream().map(this::jsoniseCells)
                .collect(Collectors.toCollection(ArrayList::new));
        InitializeFieldRequest initializeFieldRequest = new InitializeFieldRequest
                (this.joinedLobby, campo.size(), campo.get(0).size(), bombs, serializedCampo);
        try {
            String request = objectMapper.writeValueAsString(initializeFieldRequest);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

    public void initializePlayers(Cella[][] campo, int bombs) throws ServerException {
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