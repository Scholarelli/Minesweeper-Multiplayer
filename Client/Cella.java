package Client;

import com.fasterxml.jackson.annotation.JsonIgnore;

enum StatoCella {
    Bandiera,
    Scoperta,
    Coperta
}

public class Cella {
    public int x;
    public int y;
    public int contatore;
    public StatoCella statoCella = StatoCella.Coperta;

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


    @JsonIgnore
    public int getValue() {
        return contatore;
    }

    @JsonIgnore
    public boolean isBomb() {
        return contatore == -1;
    }

    public int rivela() {
        if (statoCella == StatoCella.Coperta) statoCella = StatoCella.Scoperta;
        return contatore;
    }

    @JsonIgnore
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

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getContatore() {
        return contatore;
    }

    public void setContatore(int contatore) {
        this.contatore = contatore;
    }

    public StatoCella getStatoCella() {
        return statoCella;
    }

    public void setStatoCella(StatoCella statoCella) {
        this.statoCella = statoCella;
    }
}