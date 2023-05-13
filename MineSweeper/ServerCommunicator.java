package MineSweeper;


import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ServerCommunicator {
    InetSocketAddress serverAddress;
    SocketChannel socketChannel;
    ByteBuffer buffer;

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

    public void changeIP(String IPAddress, int port) throws IOException {
        changeIP(new InetSocketAddress(IPAddress, port));
    }

    public static void main(String[] args) {

    }
}