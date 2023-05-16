package request;

import com.fasterxml.jackson.annotation.JsonFormat;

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