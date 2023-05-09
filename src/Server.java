import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Set;

public class Server {
    public ServerSocketChannel serverSocket = ServerSocketChannel.open();
    Selector selector;

    Server(String address, int port) throws IOException {
    }

    Server(int port) throws IOException {
        new Server("127.0.0.1", port);
    }

    Server() throws IOException {
        new Server("127.0.0.1", 5454);
    }

    public void run() throws IOException {
        selector = Selector.open();
        serverSocket.configureBlocking(false);
        serverSocket.bind(new InetSocketAddress("127.0.0.1", 5454));
        serverSocket.register(selector, SelectionKey.OP_ACCEPT);
        while (true) {
            selector.select();
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            for (SelectionKey key : selectedKeys) {
                if (!key.isValid()) continue;
                if (key.isAcceptable()) addChannel(selector, serverSocket);
                else if (key.isReadable()) reply((SocketChannel) key.channel(), serverSocket);
            }
            selectedKeys.clear();
//            Iterator<SelectionKey> iter = selectedKeys.iterator();
//            while (iter.hasNext()) {
//                SelectionKey key = iter.next();
//                iter.remove();
//            }
        }
    }

    public void addChannel(Selector selector, ServerSocketChannel serverSocket) throws IOException {
        System.out.println("Added something");
        SocketChannel client = serverSocket.accept();
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ);
    }

    public void reply(SocketChannel client, ServerSocketChannel serverSocket) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(256);
        if (client.read(buffer) == -1) return;
        buffer.flip();
        client.write(buffer);
        System.out.printf("Replied to someone with %s%n", new String(buffer.array()));
        buffer.clear();
    }

    public static void main(String[] args) throws IOException {
        Server server = new Server();
        server.run();
    }
}