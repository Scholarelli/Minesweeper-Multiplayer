package client;

import request.InitializeFieldRequest;

import java.util.ArrayList;
import java.util.Observable;

public class Campo extends Observable {
    private int rows; // numero di righe del campo minato
    private int columns; // numero di colonne del campo minato
    public Cella[][] field; // rappresentazione del campo minato
    final private ArrayList<Cella> changeList = new ArrayList<>();
    private int bombsCounter = 0;
    final private ArrayList<Cella> bombs = new ArrayList<>();
    private int hasWonCondition; // contatore di tutte le celle da scoprire, se 0 significa che hai vinto
    private boolean lost = false;


    public Campo() {
    }

    public Campo(int rows, int columns, int bombs) {
        crea(rows, columns, bombs);
    }

    public void crea(InitializeFieldRequest request) {
        this.rows = request.getHeight();
        this.columns = request.getWidth();
        bombsCounter = request.getBombs();
        bombs.clear();
        bombs.ensureCapacity(bombsCounter);
        this.lost = false;
        changeList.clear();
        hasWonCondition = rows * columns - bombsCounter;
        Cella[][] field = new Cella[request.field.size()][];
        for (int i = 0; i < request.field.size(); i++) {
            Cella[] row = request.field.get(i).toArray(new Cella[0]);
            for (Cella cella : row) {
                if (cella.isBomb()) {
                    bombs.add(cella);
                }
            }
            field[i] = row;
        }
        this.field = field;
    }

    public void crea(int rows, int columns, int bombs) {
        this.rows = rows;
        this.columns = columns;
        bombsCounter = bombs;
        this.lost = false;
        changeList.clear();

        // Inizializza il campo minato con tutti zeri
        field = new Cella[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                field[i][j] = new Cella(j, i);
            }
        }

        inizializza(bombs);
    }

    public void inizializza(int bombs) {
        hasWonCondition = rows * columns - bombs;
        this.bombs.clear();
        this.bombs.ensureCapacity(bombs);
        // Posiziona le mine in modo casuale sul campo minato
        // Itera finché non si sono posizionate tutte le mine
        for (int i = 0; i < bombs; i++) {
            // Genera le coordinate (x, y) di una cella casuale
            int x = (int) (Math.random() * columns);
            int y = (int) (Math.random() * rows);

            // Controlla se la cella è vuota (non già occupata da una mina)
            if (field[y][x].contatore != -1 && field[y][x].statoCella != StatoCella.Scoperta) {
                // Se la cella è vuota, posiziona una mina e incrementa il contatore
                setValore(x, y, -1);
                this.bombs.add(field[y][x]);

            }

        }

        // Aggiorniamo i contatori delle celle confinanti le bombe generate
        for (Cella bomb : this.bombs) {
            int x = bomb.x;
            int y = bomb.y;

            // Iteriamo da x -1, y-1 a x + 1, y +1 per toccare tutti i vicini
            for (int offsetX = -1; offsetX < 2; offsetX++)
                for (int offsetY = -1; offsetY < 2; offsetY++)
                    if (!(offsetY + y < 0 || offsetY + y >= rows) && // Controlliamo che l'y non sfori
                            !(offsetX + x < 0 || offsetX + x >= columns) && // Controlliamo che l'x non sfori
                            field[offsetY + y][offsetX + x].contatore != -1) // Evitiamo d'incrementare il contatore di una bomba
                        field[offsetY + y][offsetX + x].contatore++;

        }
    }

    private void setValore(int x, int y, int valore) {
        field[y][x].contatore = valore;
    }

    public int getValore(int x, int y) {
        return field[y][x].contatore;
    }

    @Override
    public void notifyObservers() {
        notifyObservers(changeList.clone());
        changeList.clear();
    }


    public StatoCella getStato(int x, int y) {
        return field[y][x].statoCella;
    }

    public void toggleBandiera(int x, int y) {
        Cella cella = field[y][x];
        if (cella.statoCella == StatoCella.Scoperta) return;
        if (cella.statoCella == StatoCella.Bandiera) {
            bombsCounter++;
            cella.statoCella = StatoCella.Coperta;
        } else if (cella.statoCella == StatoCella.Coperta) {
            if (bombsCounter == 0) return;
            bombsCounter--;
            cella.statoCella = StatoCella.Bandiera;
        }
        setChanged();
        changeList.add(field[y][x]);
    }

    public void toggleBandiera(Cella cella)  {
        toggleBandiera(cella.x, cella.y);
    }

    public int rivela(int x, int y) {
        if (getStato(x, y) == StatoCella.Bandiera) return 0;
        field[y][x].rivela();
        hasWonCondition--;
        setChanged();
        changeList.add(field[y][x]);
        if (field[y][x].contatore == -1) lost = true;
        return field[y][x].contatore;
    }

    public void rivelaTutto() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                rivela(x, y);
            }
        }
        notifyObservers();
    }

    public void rivelaVuoti(int x, int y) {
        if (x < 0 || y < 0) return;
        if (x >= columns || y >= rows) return;
        if (getStato(x, y) == StatoCella.Scoperta) return;
        if (getValore(x, y) == -1) return;
        rivela(x, y);
        setChanged();
        changeList.add(field[y][x]);
        if (getValore(x, y) != 0) return;
        for (int offsetX = -1; offsetX < 2; offsetX++)
            for (int offsetY = -1; offsetY < 2; offsetY++) {
                if(offsetY != 0 && offsetX != 0) rivelaVuoti(x + offsetX, y + offsetY);
            }
    }

    public void rivelaAdiacenti(int x, int y) {
        int valore = rivela(x, y);
        if (valore != 0) return;
        for (int offsetX = -1; offsetX < 2; offsetX++)
            for (int offsetY = -1; offsetY < 2; offsetY++)
                rivelaVuoti(x + offsetX, y + offsetY);
    }

    public void rivelaAdiacenti(Cella cella) {
        rivelaAdiacenti(cella.x, cella.y);
    }

    public boolean hasWon() {
        for (Cella bomb : bombs)
            if (bomb.statoCella == StatoCella.Coperta) return false;
        return !lost && hasWonCondition == 0;
    }

    public boolean hasLost() {
        return lost;
    }

    public int getBombsCounter() {
        return (int) (bombsCounter - bombs.stream().filter(cella -> cella.statoCella == StatoCella.Scoperta).count());
    }

    public int getBombsNum() {
        return bombs.size();
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    @Override
    public String toString() {
        for (Cella[] celle : field) {
            for (Cella cella : celle) {
                if (cella.getValue() != -1) System.out.printf(" %s ", cella.getTestuale());
                else System.out.printf("%s ", cella.getTestuale());
            }
            System.out.println();
        }
        return "";
    }
}