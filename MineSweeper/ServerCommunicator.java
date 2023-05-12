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


    public static void main(String[] args) {

    }
}