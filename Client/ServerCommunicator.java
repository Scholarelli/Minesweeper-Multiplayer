package Client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;

public class ServerCommunicator {
    InetSocketAddress serverAddress;
    SocketChannel socketChannel;
    JsonMapper objectMapper = new JsonMapper();
    public String joinedLobby = null;
    public String username = null;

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
    }

    public void connect() throws IOException {
        this.socketChannel = SocketChannel.open(this.serverAddress);
    }

    public void connect(String ipAddress, int port) throws IOException {
        connect(new InetSocketAddress(ipAddress, port));
    }

    public void changeIP(String IPAddress, int port) throws IOException, ClosedChannelException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public void changeIP(InetSocketAddress newIP) throws IOException, ClosedChannelException {
        serverAddress = newIP;
        socketChannel.close();
        socketChannel.connect(serverAddress);
    }

    private static String getString(ByteBuffer buffer) {
        return new String(buffer.array()).trim();
    }

    private String sendMessage(byte[] message) {
        ByteBuffer buffer = ByteBuffer.allocate(4096);
        String response = null;
        try {
            socketChannel.write(ByteBuffer.wrap(message));
            socketChannel.read(buffer);
            response = getString(buffer);
            buffer.clear();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return response;
    }

    private String sendMessage(String message) {
        return sendMessage(message.getBytes());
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

    public void createLobby(String lobbyName, String password) {
        CreateRequest createRequest = new CreateRequest(lobbyName, password);
        try {
            String jsonRequest = objectMapper.writeValueAsString(createRequest);
//            System.out.println(jsonRequest);
            sendMessage(jsonRequest);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public Result joinLobby(String lobbyName, String password) {
        JoinRequest joinRequest = new JoinRequest(lobbyName);
        try {
            String jsonRequest = objectMapper.writeValueAsString(joinRequest);
            String response = sendMessage(jsonRequest);
//            System.out.println(response);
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
        LeaveRequest leaveRequest = new LeaveRequest(this.joinedLobby);
        try {

            String response = objectMapper.writeValueAsString(leaveRequest);
            sendMessage(response);
            this.joinedLobby = null;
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
            ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>() {});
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
            ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>(){});
            return response;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean isConnected() {
        if (socketChannel == null) return false;
        return socketChannel.isConnected();
    }
}