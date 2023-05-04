package MineSweeper;


enum StatoCella {
    Bandiera,
    Scoperta,
    Coperta
}

public class Cella  {
    int contatore;
    StatoCella statoCella = StatoCella.Coperta;

    public Cella() {
        contatore = 0;
    }

    public Cella(int contatore) {
        this.contatore = contatore;
    }

    public boolean isBomb() {
        return contatore == -1;
    }

    public void flag() {
        if (statoCella == StatoCella.Coperta) statoCella = StatoCella.Bandiera;
        else if (statoCella == StatoCella.Bandiera) statoCella = StatoCella.Coperta;
    }

    public boolean scoperta() {
        boolean a=false;
        if (statoCella == StatoCella.Coperta) {
            statoCella = StatoCella.Scoperta;
            a = true;
        }
        return a;
    }

    public String coperta() {
        if (statoCella == StatoCella.Coperta) return "X";
        else if (statoCella == StatoCella.Bandiera) return "F";
        return String.format("%d", contatore);
    }

    @Override
    public String toString() {
        return "Cella{" +
                "contatore = " + contatore +
                ", statoCella = " + statoCella + coperta() +
                '}';
    }


}