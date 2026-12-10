/**
 * Partie B : Acteur Spécialiste (implémente Runnable avec un TypePanne dédié).
 * Surveille uniquement sa propre file d'attente, répare sa spécialité (200 ms hors verrou),
 * et signale lorsque la voiture est intégralement réparée.
 */
public class Specialiste implements Runnable {
    private final TypePanne specialite;
    private final AtelierGarage atelier;

    public Specialiste(TypePanne specialite, AtelierGarage atelier) {
        this.specialite = specialite;
        this.atelier = atelier;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 1. Attente sur SA propre file / Condition dédiée
                Voiture v = atelier.prendreVoiturePourReparation(specialite);

                // 2. Simulation de la réparation HORS du verrou de l'atelier
                // (Les 3 spécialistes réparent en vrai parallèle !)
                Thread.sleep(200);
                System.out.println("    [Spécialiste " + specialite + "] Panne " + specialite
                        + " réparée sur " + v.getId());

                // 3. Validation thread-safe (méthode synchronized de Voiture)
                boolean entierementReparee = v.validerReparation(specialite);
                if (entierementReparee) {
                    System.out.println("[OK - TERMINÉ] La voiture " + v.getId()
                            + " est INTÉGRALEMENT réparée (" + v.getPannes() + ") !");
                }

            } catch (InterruptedException e) {
                // Restaure le drapeau d'interruption pour quitter proprement la boucle while
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("[Spécialiste " + specialite + "] Fin de service.");
    }
}
