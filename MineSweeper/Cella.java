package MineSweeper;

enum StatoCella {
    Bandiera,
    Scoperta,
    Coperta
}

public class Cella {
    int x;
    int y;
    public int contatore;
    StatoCella statoCella = StatoCella.Coperta;

    public Cella() {
        contatore = 0;
    }

    public Cella(int x, int y) {
        this.x = x;
        this.y = y;
        contatore = 0;
    }

    public Cella(int x, int y, int contatore) {
        this.x = x;
        this.y = y;
        this.contatore = contatore;
    }


    public int getValue() {
        return contatore;
    }

    public boolean isBomb() {
        return contatore == -1;
    }

    public int rivela() {
        if (statoCella == StatoCella.Coperta) statoCella = StatoCella.Scoperta;
        return contatore;
    }

    public String getTestuale() {
        if (statoCella == StatoCella.Coperta)
            return "X";
        else if(statoCella == StatoCella.Bandiera) {
            return "B";
        }
        return String.format("%d", contatore);

    }

    @Override
    public String toString() {
        return "Cella{" +
                "contatore = " + contatore +
                "x = " + x + " y = " + y +
                ", statoCella = " + statoCella + getTestuale() +
                '}';
    }
}