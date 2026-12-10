import java.util.List;
import java.util.ArrayList;

/**
 * TD2 - Exercice 2 : Liste partagée, conflits (Race Conditions) et granularité du verrouillage.
 *
 * Définition d'un conflit (cours) : 2 accès concurrents à une MÊME donnée partagée dont au moins 1 est une ÉCRITURE.
 * - 2 threads consultent le même élément (lecture/lecture) -> PAS de conflit.
 * - 2 threads incrémentent le même élément (lecture+écriture / lecture+écriture) -> CONFLIT (perte d'incrément) !
 */
class Liste{

    List<Integer> liste;

    // ⚠️ ATTENTION BUG JAVA (présent dans l'énoncé du TD !) :
    // 'public void Liste()' avec 'void' n'est PAS un constructeur, c'est une méthode ordinaire !
    // En appelant 'new Liste()', 'liste' resterait 'null' -> NullPointerException.
    // Pour un vrai constructeur, il faut écrire : public Liste() { ... } (sans 'void').
    public void Liste(){
        liste = new ArrayList<Integer>();
    }

    /**
     * Lecture synchronisée sur 'this' : nécessaire si un autre thread modifie la même case en même temps
     * pour garantir la visibilité mémoire et l'exclusion mutuelle.
     */
    public synchronized int get(int index){
        return liste.get(index);
    }

    /**
     * Section critique : lecture -> calcul (+1) -> écriture (opération NON atomique sans synchronized).
     *
     * Limite de cette solution (Questions 2.3 & 2.4 - Grain du verrouillage) :
     * - Ici 'synchronized' verrouille TOUTE l'instance 'this' (verrouillage à GROS GRAIN).
     * - Si Thread 1 incrémente l'index 0 et Thread 2 incrémente l'index 5, Thread 2 est quand même bloqué !
     * - Solution à GRAIN FIN : avoir un tableau/liste de verrous (un objet verrou par case : synchronized(verrous.get(index)))
     *   ou stocker directement des AtomicInteger dans la liste (liste.get(index).incrementAndGet()).
     */
    public synchronized void incrémente(int index){
        int valeur = liste.get(index);
        valeur = valeur +1;
        liste.set(index,valeur);
    }
}