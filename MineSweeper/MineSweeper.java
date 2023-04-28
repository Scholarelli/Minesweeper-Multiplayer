package MineSweeper;




public class Minesweeper {



    private int n = 10; // numero di righe del campo minato
    private int m = 10; // numero di colonne del campo minato
    private int k = 15; // numero di mine sul campo minato
    private Cella[][] field = new Cella[n][m]; // rappresentazione del campo minato
    private int y = 0;
    private int x = 0;


    public Minesweeper() {

        // Inizializza il campo minato con tutti zeri

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {

                field[i][j]=new Cella();

            }

        }


        // Posiziona le mine in modo casuale sul campo minato
        // Contatore delle mine posizionate
        int cnt = 0;

        // Cicla finché non si sono posizionate tutte le mine
        while (cnt < k) {
            // Genera le coordinate (x, y) di una cella casuale
            x = (int) (Math.random() * n);
            y = (int) (Math.random() * m);

            // Controlla se la cella è vuota (non già occupata da una mina)
            if (field[x][y].contatore != -1) {
                // Se la cella è vuota, posiziona una mina e incrementa il contatore
                field[x][y].contatore = -1;
                cnt++;

            }

        }


        for (y = 0; y < n; y++) {//righe
            for (x = 0; x < m; x++) {//colonne
                if (field[y][x].contatore == -1) continue;
                cnt = 0;

                // Controllo celle adiacenti
                if (y > 0 && field[y - 1][x].contatore == -1) {//controlla sopra
                    cnt++;
                }

                if (y < n - 1 && field[y + 1][x].contatore == -1) {//controlla sotto
                    cnt++;
                }

                if (x > 0 && field[y][x - 1].contatore == -1) {//controlla a sinistra
                    cnt++;
                }

                if (x < m - 1 && field[y][x + 1].contatore == -1) {//controlla a destra
                    cnt++;
                }

                if (y > 0 && x < m - 1 && field[y - 1][x + 1].contatore == -1) {//controlla in alto a destra
                    cnt++;
                }

                if (y > 0 && x > 0 && field[y - 1][x - 1].contatore == -1) {//controlla in alto a sinistra
                    cnt++;
                }

                if (y < n - 1 && x < m - 1 && field[y + 1][x + 1].contatore == -1) {//controlla in basso a destra
                    cnt++;
                }

                if (y < n - 1 && x > 0 && field[y + 1][x - 1].contatore == -1) {//controlla in basso a sinistra
                    cnt++;
                }

                field[y][x].contatore = cnt;

            }
        }



        for (y = 0; y < n; y++) {
            for (x = 0; x < m; x++) {
                System.out.print(field[y][x] + "    ");

            }
            System.out.println();
        }


        System.out.println();
        System.out.println();


    }

    public  int rivela(int x, int y) {
        field[y][x].rivela();
        return field[y][x].contatore;
    }
}
