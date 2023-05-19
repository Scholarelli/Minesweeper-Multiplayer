package request;

import java.util.ArrayList;

public class UpdateCellsRequest extends Request {
    ArrayList<String> cells;

    public UpdateCellsRequest(String lobbyName, ArrayList<String> cells) {
        super(lobbyName);
        this.cells = cells;
        requestType = RequestType.UPDATECELLS;
    }

    public UpdateCellsRequest() {
        this(null, null);
    }

    public ArrayList<String> getCells() {
        return cells;
    }

    public void setCells(ArrayList<String> cells) {
        this.cells = cells;
    }
}