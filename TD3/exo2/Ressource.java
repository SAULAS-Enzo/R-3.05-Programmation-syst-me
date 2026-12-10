import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * TD3 - Exercice 2 : Problème des Lecteurs-Écrivains avec ReentrantReadWriteLock.
 *
 * Pourquoi ne pas utiliser synchronized ou ReentrantLock classique ? (Question 2.2)
 * - Un verrou classique impose une exclusion mutuelle TOTALE : un lecteur bloquerait les autres lecteurs,
 *   alors que plusieurs lectures simultanées sans écriture ne créent AUCUN conflit !
 *
 * Règles du ReadWriteLock :
 * - readLock()  (verrou partagé)  : plusieurs lecteurs peuvent le détenir EN MÊME TEMPS, tant qu'aucun écrivain n'écrit.
 * - writeLock() (verrou exclusif) : UN SEUL écrivain à la fois, et AUCUN lecteur en même temps.
 */
public class Ressource {

    private String data;
    private ReentrantReadWriteLock rwLock;
    

    public Ressource(String data) {
        this.data = data;
        this.rwLock = new ReentrantReadWriteLock();
    }
    
    public void ecrire(String nvd){

        // Verrouillage EXCLUSIF en écriture (attend que tous les lecteurs/écrivains actifs aient terminé)
        rwLock.writeLock().lock();
        // ⚠️ BONNE PRATIQUE TP : toujours entourer la modification d'un try { this.data = nvd; } finally { rwLock.writeLock().unlock(); }
        this.data = nvd;
        rwLock.writeLock().unlock();

    }

    public String lire(int id){

        // Verrouillage PARTAGÉ en lecture : Jean Eude et AntoineLaVariable peuvent entrer ici simultanément !
        rwLock.readLock().lock();
        System.out.println("Début lecture de " + id);

        try {
            // Pause de 2s permettant d'observer à l'écran que les 2 lecteurs lisent bien en parallèle
            Thread.sleep(2000);
            return this.data;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            rwLock.readLock().unlock(); // exécuté automatiquement juste avant le retour !
        }
        
    }
}
