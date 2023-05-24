package client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ServerSender {
    private final ServerConnection serverConnection;
    private final JsonMapper objectMapper = new JsonMapper();

    ServerSender(ServerConnection serverConnection) {
        this.serverConnection = serverConnection;
    }

    private String jsonise(Request request) throws JsonProcessingException {
        return objectMapper.writeValueAsString(request);
    }

    private void sendMessage(String message) throws ServerException {
        try {
            serverConnection.write(message);
        } catch (SocketException e) {
            throw new ServerException("Il server socket è morto: " + e.getMessage());
        } catch (IOException e) {
            throw new ServerException(e.getMessage());
        }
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

    public void createLobby(String lobbyName, String password) throws ServerException {
        CreateRequest createRequest = new CreateRequest(lobbyName, password);
        try {
            sendMessage(jsonise(createRequest));
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }

    public void joinLobby(String lobbyName, String password) throws ServerException {
        JoinRequest joinRequest = new JoinRequest(lobbyName, password);
        try {
            sendMessage(jsonise(joinRequest));
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }

    public void joinLobby(String lobbyName) throws ServerException {
        joinLobby(lobbyName, null);
    }

    public void leaveLobby(String joinedLobby) throws ServerException {
        LeaveRequest leaveRequest = new LeaveRequest(joinedLobby);
        try {
            sendMessage(jsonise(leaveRequest));
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare risposta del server");
        }
    }
    public void getLobbies() throws ServerException {
        GetLobbyRequest getLobbyRequest = new GetLobbyRequest();
        try {
            sendMessage(jsonise(getLobbyRequest));
            // Per deserializzare le liste è necessario usare TypeReference per motivi di Type Erasure
//            ArrayList<String[]> response = getValue(sendMessage(jsonRequest),
//                    new TypeReference<ArrayList<String[]>>() {
//                    });
//            return response;
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

    public void getPlayers(String lobbyName) throws ServerException {
        GetPlayersRequest getPlayersRequest = new GetPlayersRequest(lobbyName);
        try {
            sendMessage(jsonise(getPlayersRequest));
//            ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>() {
//            });
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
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

    public void syncPlayers(ArrayList<Cella> cells, String lobbyName) throws ServerException {
        ArrayList<String> jsonised = jsoniseCells(cells);
        UpdateCellsRequest updateCellsRequest = new UpdateCellsRequest(lobbyName, jsonised);
        try {
            String request = objectMapper.writeValueAsString(updateCellsRequest);
            System.out.println(request);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

    public void initializePlayers(ArrayList<ArrayList<Cella>> campo, int bombs, String lobbyName) throws ServerException {
        if (lobbyName == null) return;
        ArrayList<ArrayList<String>> serializedCampo = campo
                .stream().map(this::jsoniseCells)
                .collect(Collectors.toCollection(ArrayList::new));
        InitializeFieldRequest initializeFieldRequest = new InitializeFieldRequest
                (lobbyName, campo.size(), campo.get(0).size(), bombs, serializedCampo);
        try {
            String request = objectMapper.writeValueAsString(initializeFieldRequest);
            sendMessage(request);
        } catch (JsonProcessingException e) {
            throw new ServerException("Impossibile processare la risposta del server");
        }
    }

}