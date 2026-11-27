import java.util.concurrent.ThreadLocalRandom;

class Philosophe extends Thread {

    static int NOMBRE_CYCLES = 5;

    int numero;
    Table table;
    String etat = "réflexion";

    Philosophe(int numero, Table table) {
        this.numero = numero;
        this.table = table;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < NOMBRE_CYCLES; i++) {
                changerEtat("réflexion");
                Thread.sleep(dureeAleatoire());

                changerEtat("affamé");
                table.prendreFourchettes(numero);

                try {
                    changerEtat("dégustation");
                    Thread.sleep(dureeAleatoire());
                } finally {
                    table.libererFourchettes(numero);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    int dureeAleatoire() {
        return ThreadLocalRandom.current().nextInt(200, 801);
    }

    void changerEtat(String nouvelEtat) {
        etat = nouvelEtat;
        System.out.println("Philosophe " + numero + " : " + etat);
    }
}
