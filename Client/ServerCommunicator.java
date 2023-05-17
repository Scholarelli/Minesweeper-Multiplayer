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

    private String sendMessage(byte[] message)  {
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


    private <T> T  getValue(String json, final TypeReference<T> type) throws JsonProcessingException {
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
            System.out.println(jsonRequest);
            sendMessage(jsonRequest);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    public void joinLobby(String lobbyName) throws JsonProcessingException {
        JoinRequest joinRequest = new JoinRequest(lobbyName);
        String jsonRequest = objectMapper.writeValueAsString(joinRequest);
        sendMessage(jsonRequest);
    }

    public ArrayList<String[]> getLobbies() {
        GetLobbyRequest getLobbyRequest = new GetLobbyRequest();
        try {

        String jsonRequest = objectMapper.writeValueAsString(getLobbyRequest);
        // Per deserializzare a liste è necessario usare TypeReference per motivi di Type Erasure
        ArrayList<String[]> response = getValue(sendMessage(jsonRequest), new TypeReference<ArrayList<String[]>>() {});
        return response;
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    public boolean isConnected() {
        if(socketChannel == null) return false;
        return socketChannel.isConnected();
    }
}