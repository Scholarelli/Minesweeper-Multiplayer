package client;

import request.Message;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.SocketChannel;
import java.nio.channels.UnresolvedAddressException;
import java.util.Arrays;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ServerConnection {
    private InetSocketAddress address;
    private SocketChannel socket;

    ServerConnection() {
        this(null);
    }

    ServerConnection(InetSocketAddress address) {
        this.address = address;
    }

    ServerConnection(String ipAddress, int port) {
        this(new InetSocketAddress(ipAddress, port));
    }

    public void connect(InetSocketAddress socketAddress) throws ServerException {
        this.address = socketAddress;
        connect();
    }

    public void connect() throws ServerException {
        try {
            this.socket = SocketChannel.open(this.address);
        } catch (IOException e) {
            throw new ServerException(e.getMessage());
        } catch (UnresolvedAddressException e) {
            throw new ServerException("Indirizzo invalido");
        } catch (NullPointerException e) {
            throw new ServerException("Indirizzo Server non definito");
        }
    }

    public void disconnect() throws ServerException {
        changeIP(null);
        socket = null;
    }

    public void changeIP(String IPAddress, int port) throws ServerException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public void changeIP(InetSocketAddress newIP) throws ServerException {
        this.address = newIP;
        try {
            if (this.socket != null)
                this.socket.close();
        } catch (IOException e) {
            throw new ServerException("Couldn't close socket");
        }
    }

    public void write(String message) throws IOException {
        socket.write(ByteBuffer.wrap(message.getBytes()));
    }

    public String receive() throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(25000);
        try {
            socket.read(buffer);
        } catch (ClosedByInterruptException ignored) {
            return "";
        }
        return new String(buffer.array()).trim();
    }

    public boolean isConnected() {
        if (socket == null) return false;
        return socket.isConnected();
    }
}