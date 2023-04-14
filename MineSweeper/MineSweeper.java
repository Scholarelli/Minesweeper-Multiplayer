package MineSweeper;

public class MineSweeper {
    public static void main(String[] args) {

        int n=10; // numero di righe del campo minato
        int m=10; // numero di colonne del campo minato
        int k=8; // numero di mine sul campo minato
        int[][] field=new int[n][m]; // rappresentazione del campo minato




        // Inizializza il campo minato con tutti zeri
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                field[i][j] = 0;

            }

        }


        // Posiziona le mine in modo casuale sul campo minato
        // Contatore delle mine posizionate
        int count = 0;

        // Cicla finché non si sono posizionate tutte le mine
        while (count < k) {
            // Genera le coordinate (x, y) di una cella casuale
            int x = (int) (Math.random() * n);
            int y = (int) (Math.random() * m);

            // Controlla se la cella è vuota (non già occupata da una mina)
            if (field[x][y] != -1) {
                // Se la cella è vuota, posiziona una mina e incrementa il contatore
                field[x][y] = -1;
                count++;
            }
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                System.out.print(field[i][j] +"  ");
            }
            System.out.println();
        }


    }
}

