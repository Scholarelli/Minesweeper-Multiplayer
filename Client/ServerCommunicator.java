package Client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import request.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ServerCommunicator {
    InetSocketAddress serverAddress;
    SocketChannel socketChannel;
    ByteBuffer buffer;
    JsonMapper objectMapper = new JsonMapper();

    ServerCommunicator(InetSocketAddress socketAddress) throws IOException {
        this.serverAddress = socketAddress;
        this.socketChannel = SocketChannel.open(this.serverAddress);
        buffer = ByteBuffer.allocate(4096);
    }
    ServerCommunicator(String ipAddress, int port) throws IOException {
        this(new InetSocketAddress(ipAddress, port));
    }

    public void changeIP(InetSocketAddress newIP) throws IOException {
        serverAddress = newIP;
        socketChannel.close();
        socketChannel.connect(serverAddress);
        buffer.clear();

    }

    private static String getString(ByteBuffer buffer) {
        return new String(buffer.array()).trim();
    }

    private String sendMessage(byte[] message)  {
        buffer.put(ByteBuffer.wrap(message));
        String response = null;
        try {
            buffer.flip();
            socketChannel.write(buffer);
            buffer.clear();
            socketChannel.read(buffer);
            response = getString(buffer);
            System.out.println("response=" + response);
            buffer.clear();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return response;
    }
    private String sendMessage(String message) {
        return sendMessage(message.getBytes());
    }

    public void changeIP(String IPAddress, int port) throws IOException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public void createLobby() throws JsonProcessingException {
        CreateRequest createRequest = new CreateRequest("ciao", serverAddress.getAddress());
        String jsonRequest = objectMapper.writeValueAsString(createRequest);
        System.out.println(sendMessage("ciaocome"));

    }

    public static void main(String[] args) throws IOException {
        ServerCommunicator serverCommunicator = new ServerCommunicator("127.0.0.1", 8888);
        serverCommunicator.createLobby();
    }
}