package client;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.SocketChannel;
import java.nio.channels.UnresolvedAddressException;

public class ServerConnection {
    private InetSocketAddress address;
    private SocketChannel socket;
    public ServerListener serverListener;

    ServerConnection() {
        this(null);
    }

    ServerConnection(InetSocketAddress address) {
        this.address = address;
        this.serverListener = new ServerListener(this);
    }

    ServerConnection(String ipAddress, int port) {
        this(new InetSocketAddress(ipAddress, port));
    }

    public void connect(InetSocketAddress socketAddress) throws ServerException {
        this.address = socketAddress;
        serverListener.thread.interrupt();
        serverListener = new ServerListener(this);
        connect();
    }

    public void connect() throws ServerException {
        try {
            this.socket = SocketChannel.open(this.address);
            serverListener.execute();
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
        serverListener.thread.interrupt();
        serverListener = null;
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
            return null;
        }
        return new String(buffer.array()).trim();
    }

    public boolean isConnected() {
        if (socket == null) return false;
        return socket.isConnected();
    }
}