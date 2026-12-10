import java.util.Random;

/**
 * Thread Producteur : génère 'nombreProductions' messages et les dépose dans l'objet partagé Donnee.
 */
public class Producteur extends Thread {

    private final Donnee donnee;
    private final Random random;
    private final int nombreProductions;

    public Producteur(Donnee donnee) {
        this(donnee, 10);
    }

    public Producteur(Donnee donnee, int nombreProductions) {
        this.donnee = donnee;
        this.random = new Random();
        this.nombreProductions = nombreProductions;
    }

    @Override
    public void run() {
        System.out.println(">>> Producteur 1 run");
        for (int i = 1; i <= nombreProductions; i++) {
            try {
                // Appel potentiellement bloquant (wait) si la donnée précédente n'a pas encore été consommée
                donnee.ajouter("Message_" + i);
                // Pause hors de la section critique pour simuler un temps de fabrication aléatoire
                Thread.sleep(random.nextInt(50));

            } catch (InterruptedException e) {
                // Bonne pratique Java : restaurer le statut d'interruption avant de quitter le thread
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
