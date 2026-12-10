/*
 * ============================================================================
 * PARTIE C : RÉPONSES AUX QUESTIONS RAPIDES
 * ============================================================================
 *
 * 1. Conception (1 Condition par spécialité vs 1 Condition commune) :
 *    - Si les 3 spécialistes partageaient une seule Condition commune, un appel à signal()
 *      lors de l'ajout d'une panne MECANIQUE pourrait réveiller le CARROSSIER (qui se rendormirait
 *      aussitôt car sa file est vide, tandis que le mécanicien resterait endormi -> signal perdu / blocage !).
 *    - Pour éviter ce blocage avec une Condition unique, on serait obligé d'utiliser signalAll(),
 *      ce qui réveillerait inutilement tous les spécialistes à chaque voiture ("Thundering Herd Problem",
 *      ou réveil massif inutile entraînant des changements de contexte coûteux).
 *    - Avec une Condition dédiée par TypePanne dans une Map, conditionsSpecialistes.get(panne).signal()
 *      réveille UNIQUEMENT et directement le spécialiste concerné.
 *
 * 2. Piège de tryLock() dans tenterDepotRapide :
 *    - Si tryLock() retourne false (le thread n'a PAS obtenu le verrou) et que l'on exécute quand même
 *      lock.unlock() dans un bloc finally, la JVM lève une IllegalMonitorStateException (car seul le
 *      thread propriétaire du verrou a le droit de le déverrouiller).
 *    - Pour l'éviter : tester 'if (!lock.tryLock()) { return false; }' AVANT d'entrer dans le bloc
 *      'try { ... } finally { lock.unlock(); }'. Ainsi, on n'entre dans le try/finally QUE si le verrou
 *      a effectivement été acquis.
 *
 * 3. Attente (while plutôt que if autour de await()) :
 *    - Un thread endormi dans await() peut subir un "réveil parasite" (spurious wakeup de l'OS/JVM)
 *      sans qu'aucun signal() n'ait été émis, ou bien un autre thread concurrent (ex. le 2e diagnosticien
 *      ou un client rapide) a pu consommer la place / la voiture juste avant que le thread réveillé
 *      ne réacquière le verrou.
 *    - La boucle 'while' force le thread à RETESTER la condition dès qu'il reprend le verrou, et à se
 *      rendormir si la condition d'attente est toujours vraie (avec un 'if', il poursuivrait sur une file
 *      vide ou pleine et corromprait l'état).
 * ============================================================================
 */

import java.util.*;
import java.util.concurrent.locks.*;

public class AtelierGarage {
    private final int capaciteAccueil;
    private final Queue<Voiture> fileAccueil = new LinkedList<>();
    private final Map<TypePanne, Queue<Voiture>> filesSpecialistes = new EnumMap<>(TypePanne.class);

    // TODO 1 : Déclarer le ReentrantLock, les Conditions d'accueil et la Map<TypePanne, Condition>
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition accueilNonPlein = lock.newCondition(); // Attente des clients quand l'accueil est plein
    private final Condition accueilNonVide = lock.newCondition();  // Attente des diagnosticiens quand l'accueil est vide
    private final Map<TypePanne, Condition> conditionsSpecialistes = new EnumMap<>(TypePanne.class);

    public AtelierGarage(int capaciteAccueil) {
        this.capaciteAccueil = capaciteAccueil;
        for (TypePanne type : TypePanne.values()) {
            filesSpecialistes.put(type, new LinkedList<>());
            // TODO 2 : Initialiser la Condition associée à ce TypePanne
            conditionsSpecialistes.put(type, lock.newCondition());
        }
    }

    /**
     * Dépose une voiture à l'accueil (attend si la file d'accueil est pleine).
     */
    public void deposerVoitureAccueil(Voiture v) throws InterruptedException {
        // TODO 3
        lock.lock();
        try {
            while (fileAccueil.size() >= capaciteAccueil) {
                System.out.println("[Accueil] Plein (" + fileAccueil.size() + "/" + capaciteAccueil
                        + "), " + v.getId() + " attend...");
                accueilNonPlein.await();
            }

            fileAccueil.add(v);
            System.out.println("[Accueil] " + v.getId() + " déposée (" + fileAccueil.size()
                    + "/" + capaciteAccueil + ") - pannes : " + v.getPannes());

            // Réveille UN diagnosticien qui attendait qu'une voiture arrive à l'accueil
            accueilNonVide.signal();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Client pressé : tente d'acquérir le verrou sans bloquer (tryLock).
     * Si le verrou est pris OU si l'accueil est plein, repart immédiatement (return false).
     */
    public boolean tenterDepotRapide(Voiture v) {
        // TODO 4 : Tester tryLock() AVANT le bloc try/finally pour éviter IllegalMonitorStateException !
        if (!lock.tryLock()) {
            System.out.println("[Dépôt Rapide] Verrou occupé -> " + v.getId() + " repart immédiatement !");
            return false;
        }
        try {
            if (fileAccueil.size() >= capaciteAccueil) {
                System.out.println("[Dépôt Rapide] Accueil plein (" + fileAccueil.size() + "/" + capaciteAccueil
                        + ") -> " + v.getId() + " repart immédiatement !");
                return false;
            }

            fileAccueil.add(v);
            System.out.println("[Dépôt Rapide] Succès ! " + v.getId() + " déposée (" + fileAccueil.size()
                    + "/" + capaciteAccueil + ") - pannes : " + v.getPannes());

            // Ne pas oublier de prévenir un diagnosticien qu'une voiture vient d'arriver !
            accueilNonVide.signal();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Diagnosticien : prend la prochaine voiture à l'accueil (attend si vide).
     */
    public Voiture prendreVoiturePourDiagnostic() throws InterruptedException {
        // TODO 5
        lock.lock();
        try {
            while (fileAccueil.isEmpty()) {
                accueilNonVide.await();
            }

            Voiture v = fileAccueil.poll();
            System.out.println("[Accueil -> Diag] " + v.getId() + " prise en charge par "
                    + Thread.currentThread().getName() + " (places occupées : "
                    + fileAccueil.size() + "/" + capaciteAccueil + ")");

            // Une place vient de se libérer à l'accueil -> on réveille UN client en attente
            accueilNonPlein.signal();
            return v;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Diagnosticien : ajoute la voiture dans la file de CHAQUE spécialiste concerné
     * par v.getPannes() et réveille uniquement les spécialistes concernés.
     */
    public void dispatcherVersSpecialistes(Voiture v) {
        // TODO 6
        lock.lock();
        try {
            System.out.println("[Dispatch] " + v.getId() + " envoyée vers : " + v.getPannes());
            for (TypePanne panne : v.getPannes()) {
                filesSpecialistes.get(panne).add(v);
                // Réveille UNIQUEMENT le spécialiste de cette panne !
                conditionsSpecialistes.get(panne).signal();
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Spécialiste : attend que SA file contienne une voiture, puis la retire.
     */
    public Voiture prendreVoiturePourReparation(TypePanne specialite) throws InterruptedException {
        // TODO 7
        lock.lock();
        try {
            Queue<Voiture> maFile = filesSpecialistes.get(specialite);
            Condition maCondition = conditionsSpecialistes.get(specialite);

            while (maFile.isEmpty()) {
                maCondition.await();
            }

            return maFile.poll();
        } finally {
            lock.unlock();
        }
    }
}
