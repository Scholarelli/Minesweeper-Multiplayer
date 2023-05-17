package request;

public enum RequestType {
    CREATE("create"),
    GETLOBBY("getlobby"),
    JOIN("join"),
    KICK("kick"),
    LEAVE("leave"),
    SYNC("sync"),
    GETPLAYERS("getplayers");


    RequestType(String name) {
    }
}