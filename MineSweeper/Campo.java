package MineSweeper;

import java.util.ArrayList;
import java.util.Observable;

public class Campo extends Observable {
    private int rows; // numero di righe del campo minato
    private int columns; // numero di colonne del campo minato
    private int bombs; // numero di mine sul campo minato
    public Cella[][] field; // rappresentazione del campo minato
    private ArrayList<Cella> changeList = new ArrayList<>();


    public Campo() {
        this(10, 10, 15);
    }

    public Campo(int rows, int columns, int bombs) {
        this.rows = rows;
        this.columns = columns;
        this.bombs = bombs;

        // Inizializza il campo minato con tutti zeri
        field = new Cella[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                field[i][j] = new Cella(j, i);
            }
        }

        inizializza();
    }

    public void inizializza() {
        // Posiziona le mine in modo casuale sul campo minato
        ArrayList<int[]> bombsCoordinates = new ArrayList<>(bombs);
        // Itera finché non si sono posizionate tutte le mine
        for (int i = 0; i < bombs; i++) {
            // Genera le coordinate (x, y) di una cella casuale
            int x = (int) (Math.random() * columns);
            int y = (int) (Math.random() * rows);

            // Controlla se la cella è vuota (non già occupata da una mina)
            if (field[y][x].contatore != -1 || field[y][x].statoCella != StatoCella.Scoperta) {
                // Se la cella è vuota, posiziona una mina e incrementa il contatore
                setValore(x, y, -1);
                bombsCoordinates.add(new int[]{x, y});

            }

        }

        // Aggiorniamo i contatori delle celle confinanti le bombe generate
        for (int[] coordinates : bombsCoordinates) {
            int x = coordinates[0];
            int y = coordinates[1];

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
            cella.statoCella = StatoCella.Coperta;
        } else {
            cella.statoCella = StatoCella.Bandiera;
        }
        setChanged();
        changeList.add(field[y][x]);
    }

    public int rivela(int x, int y) {
        if (getStato(x, y) == StatoCella.Bandiera) return 0;
        field[y][x].rivela();
        setChanged();
        changeList.add(field[y][x]);
        return field[y][x].contatore;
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
        rivelaVuoti(x + 1, y);
        rivelaVuoti(x - 1, y);
        rivelaVuoti(x, y - 1);
        rivelaVuoti(x, y + 1);
    }

    public void rivelaAdiacenti(int x, int y) {
        rivela(x, y);
        rivelaVuoti(x + 1, y);
        rivelaVuoti(x - 1, y);
        rivelaVuoti(x, y - 1);
        rivelaVuoti(x, y + 1);
    }

    public void print() {
        for (Cella[] celle : field) {
            for (Cella cella : celle) {
                System.out.print(cella.getTestuale());
            }
            System.out.println();
        }
    }
}