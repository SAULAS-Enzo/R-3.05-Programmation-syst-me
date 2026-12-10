import java.util.concurrent.ThreadLocalRandom;

/**
 * TD2 - Exercice 4 : Thread représentant un philosophe alternant réflexion -> affamé -> dégustation.
 */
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
                // 1. Réflexion (hors section critique : plusieurs philosophes réfléchissent en parallèle)
                changerEtat("réflexion");
                Thread.sleep(dureeAleatoire());

                // 2. Affamé : demande bloquante des deux fourchettes sur le moniteur Table
                changerEtat("affamé");
                table.prendreFourchettes(numero);

                // 3. Dégustation : excellente pratique d'utiliser try / finally pour GARANTIR
                // que les fourchettes seront reposées même si une exception survient pendant le repas !
                try {
                    changerEtat("dégustation");
                    // Le sleep se fait HORS du synchronized de Table : jusqu'à 2 philosophes non-voisins
                    // peuvent donc manger simultanément !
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
        // ThreadLocalRandom est idéal en programmation multi-thread (pas de contention entre threads)
        return ThreadLocalRandom.current().nextInt(200, 801);
    }

    void changerEtat(String nouvelEtat) {
        etat = nouvelEtat;
        System.out.println("Philosophe " + numero + " : " + etat);
    }
}
