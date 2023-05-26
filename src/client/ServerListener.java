package client;

import com.fasterxml.jackson.databind.json.JsonMapper;
import request.Message;
import request.MessageFactory;

import java.io.IOException;
import java.nio.channels.ClosedByInterruptException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class ServerListener implements Runnable {
    ServerConnection connection;
    Thread thread;
    protected BlockingQueue<Message> messages = new LinkedBlockingQueue<>(30);
    ServerListener(ServerConnection connection) {
        this.connection = connection;
    }

    public void execute() {
        this.thread = new Thread(this);
        this.thread.start();
    }

    @Override
    public void run() {
        while(true) {
            try {
                String response = connection.receive();
                System.out.println(response);
                Message message = MessageFactory.getMessage(response);
                messages.put(message);
            } catch (IOException | InterruptedException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}