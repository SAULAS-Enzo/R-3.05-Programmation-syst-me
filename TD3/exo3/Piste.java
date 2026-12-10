package TD3.exo3;

/**
 * TD3 - Exercice 3 (Bonus) : Gestionnaire de piste d'aéroport avec priorité aux atterrissages (ébauche).
 *
 * 🎯 MODÈLE COMPLET À CONNAÎTRE POUR LE TP NOTÉ (Exclusion mutuelle + Priorité avec 2 Conditions) :
 * C'est ICI (dans la ressource partagée Piste, et NON dans le thread Avion !) que doivent se trouver :
 *   - private final Lock lock = new ReentrantLock();
 *   - private final Condition attenteAtterrissage = lock.newCondition();
 *   - private final Condition attenteDecollage    = lock.newCondition();
 *   - private boolean libre = true;
 *   - private int avionsEnVolEnAttente = 0; // Compteur indispensable pour donner la priorité aux atterrissages !
 *
 * Algorithme des 3 méthodes de Piste :
 * 1. demanderAtterrissage() :
 *      lock.lock();
 *      try {
 *          avionsEnVolEnAttente++;
 *          while (!libre) { attenteAtterrissage.await(); }
 *          avionsEnVolEnAttente--;
 *          libre = false;
 *      } finally { lock.unlock(); }
 *
 * 2. demanderDecollage() :
 *      lock.lock();
 *      try {
 *          // Un avion au sol attend si la piste est occupée OU si un avion en vol attend d'atterrir !
 *          while (!libre || avionsEnVolEnAttente > 0) { attenteDecollage.await(); }
 *          libre = false;
 *      } finally { lock.unlock(); }
 *
 * 3. liberer() :
 *      lock.lock();
 *      try {
 *          libre = true;
 *          // Priorité stricte : on réveille un atterrissage s'il y en a, sinon un décollage !
 *          // (Note : si beaucoup d'avions atterrissent en continu, les décollages subissent une FAMINE / starvation).
 *          if (avionsEnVolEnAttente > 0) { attenteAtterrissage.signal(); }
 *          else                          { attenteDecollage.signal(); }
 *      } finally { lock.unlock(); }
 */
public class Piste {

    private String numero;
    
    Piste(String numero){
        this.numero = numero;
    }

    boolean estLibre(){return false;}

    void occuper(){}

    void liberer(){}
}
