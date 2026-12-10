package TD3.exo3;

import java.util.concurrent.locks.ReentrantLock;

/**
 * TD3 - Exercice 3 : Thread représentant un avion utilisant une Piste partagée (ébauche).
 *
 * ⚠️ 4 ERREURS CLASSIQUES DE TP À RETENIR SUR CETTE ÉBAUCHE :
 * 1. Où placer le verrou ? Ici 'private ReentrantLock lock;' est un attribut de Avion : chaque avion aurait
 *    donc SON PROPRE verrou privé (aucune exclusion mutuelle entre avions !) + il vaut 'null' (NullPointerException).
 *    => Le verrou DOIT être un attribut de la RESSOURCE PARTAGÉE ({@link Piste}), jamais du Thread !
 * 2. Méthode run() manquante : Avion hérite de Thread, mais ne redéfinit pas '@Override public void run()'.
 *    Appeler a380.start() dans Main lance donc un thread vide qui se termine immédiatement sans appeler decolle/atterri !
 * 3. Durée du verrouillage : si on garde le verrou pendant le 'Thread.sleep(5000)', aucun autre avion ne peut même
 *    s'inscrire dans la file d'attente (avionsEnVolEnAttente++). Il faut verrouiller uniquement dans demanderAtterrissage()
 *    et liberer(), et faire le Thread.sleep(5000) ENTRE les deux (en utilisant un bloc try / finally pour garantir p.liberer()).
 * 4. lock.unlock() ligne 24 n'est pas dans un bloc 'finally'.
 */
public class Avion extends Thread {
    
    private String nom;
    private ReentrantLock lock; // ⚠️ À déplacer dans Piste (et à initialiser avec new ReentrantLock()) !

    Avion(String nom) {
        this.nom = nom;
    }

    void decolle(Piste p){
        lock.lock();
        try {
            p.occuper();
            System.out.println(this.nom + "decolle ...");
            Thread.sleep(5000);
            p.liberer();
            System.out.println(this.nom + "est en l'air ...");
        } catch (InterruptedException e) {}

        lock.unlock();
        
    }

    void atterri(Piste p){
        try {
            p.occuper();
            System.out.println(this.nom + "atterri ...");
            Thread.sleep(5000);
            p.liberer();
            System.out.println(this.nom + "est au parking");
        } catch (InterruptedException e) {}
        
    }
}
