package request;

public enum RequestType {
    CREATE("create"),
    GETLOBBY("getlobby"),
    JOIN("join"),
    KICK("kick"),
    LEAVE("leave"),
    UPDATECELLS("updatecells"),
    INITIALIZE("initialize"),
    GETPLAYERS("getplayers");


    RequestType(String name) {
    }
}