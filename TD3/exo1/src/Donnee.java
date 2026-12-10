import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;

/**
 * TD3 - Exercice 1 : Producteur-Consommateur avec verrou explicite (ReentrantLock) et Condition.
 *
 * Correspondance Moniteur (TD2) -> Verrou explicite (TD3) :
 * - synchronized       -> lock.lock() suivi OBLIGATOIREMENT de try { ... } finally { lock.unlock(); }
 * - wait()             -> condition.await()
 * - notify()           -> condition.signal()
 * - notifyAll()        -> condition.signalAll()
 *
 * ⚠️ POINTS À COMPLÉTER / CORRIGER POUR LES QUESTIONS 1.1 & 1.2 DU TD3 :
 * 1. Stock borné (Q1.2) : ajouter un attribut 'private final int capaciteMax = 4;'
 * 2. Deux files d'attente (Condition) distinctes sur le MÊME verrou pour éviter le Thundering Herd de signalAll() :
 *    - Condition nonPlein = lock.newCondition(); // file d'attente réservée aux Producteurs
 *    - Condition nonVide  = lock.newCondition(); // file d'attente réservée aux Consommateurs
 *    => Dans ajouter() : while (datas.size() == capaciteMax) { nonPlein.await(); } ... puis nonVide.signal(); (réveille 1 seul consommateur !)
 *    => Dans recuperer() : while (datas.isEmpty()) { nonVide.await(); } ... puis nonPlein.signal(); (réveille 1 seul producteur !)
 */
public class Donnee {

    private final List<String> datas;
    // Verrou explicite réentrant remplaçant 'synchronized'
    private final Lock lock = new ReentrantLock();
    // Condition liée à ce verrou (remplace le Wait Set unique du moniteur)
    private final Condition disponible = lock.newCondition();

    public Donnee() {
        this(new ArrayList<>());
    }

    public Donnee(List<String> datas) {
        this.datas = new ArrayList<>(datas);
    }

    public void ajouter(String nouvelleDonnee) throws InterruptedException {
        // ⚠️ PIÈGE CONCURRENCE : cet affichage lit et parcourt 'this.datas' AVANT lock.lock() !
        // Comme ArrayList n'est pas thread-safe, si un autre thread fait add() ou remove(0) au même instant,
        // datas.toString() peut lever une ConcurrentModificationException. Toujours lire 'datas' SOUS le verrou !
        System.out.println("<<< DONNES : " + this.datas);
        lock.lock();
        try {
            // (Pour Q1.2 : ajouter ici 'while (datas.size() == capaciteMax) { nonPlein.await(); }')
            datas.add(nouvelleDonnee);
            System.out.println("Producteur a ajouté : " + nouvelleDonnee);
            // Avec deux Conditions séparées (nonVide / nonPlein), un simple nonVide.signal() suffirait ici !
            disponible.signalAll();
        } finally {
            // RÈGLE D'OR TP : unlock() DOIT TOUJOURS être dans un bloc 'finally' pour garantir la libération
            // du verrou même en cas d'exception (ex. InterruptedException) ou de 'return' anticipé.
            lock.unlock();
        }
    }

    public String recuperer() throws InterruptedException {
        lock.lock();
        try {
            // Toujours 'while' autour de await() pour revérifier la condition après réveil !
            while (datas.isEmpty()) {
                // await() relâche automatiquement 'lock' pendant l'attente et le reprend avant de continuer
                disponible.await();
            }

            // Retrait FIFO (premier entré, premier sorti)
            String donneeRecuperee = datas.remove(0);
            // (Pour Q1.2 : appeler 'nonPlein.signal();' ici avant le return pour réveiller un producteur bloqué)
            return donneeRecuperee;
        } finally {
            // S'exécute automatiquement juste avant que 'return donneeRecuperee' ne quitte la méthode !
            lock.unlock();
        }
    }
}
