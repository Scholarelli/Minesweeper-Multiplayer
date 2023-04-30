package MineSweeper;

enum StatoCella {
    Bandiera,
    Scoperta,
    Coperta
}

public class Cella {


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

    public int rivela() {

        if (statoCella == StatoCella.Coperta) statoCella = StatoCella.Scoperta;
        return contatore;
    }

    public String coperta() {

        if (statoCella == StatoCella.Coperta)
            return "X";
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