package request;

public enum RequestType {
    CREATE("create"),
    GETLOBBY("getlobby"),
    JOIN("join"),
    KICK("kick"),
    LEAVE("leave"),
    SYNC("sync");


    RequestType(String name) {
    }
}