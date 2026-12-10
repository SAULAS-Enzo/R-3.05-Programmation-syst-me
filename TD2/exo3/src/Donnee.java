 /**
 * TD2 - Exercice 3 : Modèle Producteur-Consommateur (boîte aux lettres à 1 place) avec Moniteur Java.
 *
 * Ce code illustre le patron CANONIQUE de coordination avec synchronized + wait() + notifyAll() :
 * 1. Exclusion mutuelle avec 'synchronized' (obligatoire pour appeler wait/notifyAll sur 'this', sinon IllegalMonitorStateException).
 * 2. Attente conditionnelle TOUJOURS dans une boucle 'while' (JAMAIS 'if' !) pour gérer :
 *    - les réveils parasites (spurious wakeups de l'OS/JVM) ;
 *    - la compétition entre plusieurs threads réveillés par notifyAll() (un autre thread a pu prendre la place avant nous).
 * 3. Notification avec 'notifyAll()' dès que l'état de l'objet change.
 */
public class Donnee {

    // null signifie qu'aucune donnée n'est disponible (boîte vide)
    private String data;

    public Donnee() {
        this(null);
    }

    public Donnee(String data) {
        this.data = data;
        System.out.println("DONNEE : génération de données");
    }

    /**
     * Dépose une donnée. Bloque le producteur tant que la boîte contient déjà une donnée.
     */
    public synchronized void ajouter(String nouvelleDonnee) throws InterruptedException {
        // Toujours 'while' : tant que la boîte est pleine, le producteur attend
        while (data != null) {
            System.out.println("Producteur en attente : une donnée est déjà disponible.");
            // wait() LIBÈRE temporairement le verrou de 'this' et place le thread dans le Wait Set.
            // Au réveil, le thread doit RÉACQUÉRIR le verrou avant de re-tester la condition du while.
            wait();
        }

        data = nouvelleDonnee;
        System.out.println("Producteur a ajouté : " + nouvelleDonnee);

        // Réveille TOUS les threads du Wait Set (producteurs et consommateurs).
        // ⚠️ Avec plusieurs producteurs/consommateurs, un simple notify() pourrait réveiller un AUTRE producteur
        // au lieu d'un consommateur, provoquant un blocage !
        // Limite (Question 3.3) : "Thundering Herd Problem" -> tous les threads sont réveillés pour 1 seule donnée
        // (corrigé au TD3 grâce à Lock + 2 objets Condition distincts).
        notifyAll();
    }

    /**
     * Retire et renvoie la donnée. Bloque le consommateur tant que la boîte est vide.
     */
    public synchronized String recuperer() throws InterruptedException {
        // Toujours 'while' : tant que la boîte est vide, le consommateur attend
        while (data == null) {
            System.out.println("Consommateur en attente : aucune donnée disponible.");
            wait();
        }

        String donneeRecuperee = data;
        data = null; // La boîte redevient vide
        notifyAll(); // Réveille les threads en attente (notamment un producteur bloqué)
        return donneeRecuperee;
    }
}
