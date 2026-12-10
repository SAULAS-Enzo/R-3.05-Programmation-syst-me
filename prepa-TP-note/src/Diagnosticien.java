/**
 * Partie B : Acteur Diagnosticien (implémente Runnable comme demandé par l'énoncé).
 * Récupère les voitures de la file d'accueil, les analyse hors du verrou (100 ms),
 * puis les dispatche vers les files des spécialistes concernés.
 */
public class Diagnosticien implements Runnable {
    private final String nom;
    private final AtelierGarage atelier;

    public Diagnosticien(String nom, AtelierGarage atelier) {
        this.nom = nom;
        this.atelier = atelier;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 1. Prise en charge bloquante d'une voiture à l'accueil
                Voiture v = atelier.prendreVoiturePourDiagnostic();

                // 2. Simulation du diagnostic HORS du verrou de l'atelier (les 2 diagnosticiens travaillent en parallèle)
                Thread.sleep(100);
                System.out.println("  [" + nom + "] Pannes détectées sur " + v.getId() + " : " + v.getPannes());

                // 3. Envoi simultané dans les files de tous les spécialistes nécessaires
                atelier.dispatcherVersSpecialistes(v);

            } catch (InterruptedException e) {
                // Restaure le drapeau d'interruption pour que la condition du while devienne fausse et arrête proprement le thread
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("[" + nom + "] Fin de service.");
    }
}
