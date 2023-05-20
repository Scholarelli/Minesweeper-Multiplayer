package client;

import java.io.IOException;

public class ServerException extends IOException {
    public ServerException() {
    }

    public ServerException(String message) {
        super(message);
    }
}