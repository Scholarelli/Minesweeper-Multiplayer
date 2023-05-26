package request;

import client.Cella;

import java.util.ArrayList;

public class UpdateCellsRequest extends Request {
    ArrayList<Cella> cells;

    public UpdateCellsRequest(String lobbyName, ArrayList<Cella> cells) {
        super(lobbyName);
        this.cells = cells;
    }

    public UpdateCellsRequest() {
        this(null, null);
    }

    public ArrayList<Cella> getCells() {
        return cells;
    }

    public void setCells(ArrayList<Cella> cells) {
        this.cells = cells;
    }
}