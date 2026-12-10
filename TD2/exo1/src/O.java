/**
 * TD2 - Exercice 1 : Comprendre le moniteur Java (mot-clé synchronized).
 *
 * Règles fondamentales à retenir pour le TP noté :
 * 1. Chaque instance d'objet en Java possède UN SEUL verrou intrinsèque (moniteur).
 * 2. Déclarer une méthode non-statique 'synchronized' équivaut à 'synchronized(this) { ... }'.
 * 3. Si deux threads appellent m1() (ou m1() et m2()) sur LA MÊME instance 'o', ils ne peuvent PAS
 *    s'entrelacer : le 2e thread attend dans l'Entry Set que le 1er libère le verrou de 'o'.
 * 4. En revanche, si t1 utilise 'o1' et t2 utilise 'o2' (deux instances distinctes), il y a deux verrous
 *    différents : les exécutions S'ENTRELACENT librement !
 */
public class O {

    int m=100;
    
    public synchronized void m1(int id){

        System.out.println("begin m1");
        // Question 1.4 - RÉENTRANCE : le thread courant possède DÉJÀ le verrou de 'this' (acquis en entrant dans m1).
        // En Java, les moniteurs (synchronized) et ReentrantLock sont RÉENTRANTS : le même thread peut entrer
        // dans m2() sur le même objet 'this' sans se bloquer lui-même !
        //
        // ⚠️ Question 1.5 - DEADLOCK (Interblocage) : si m1(int id, O autre) appelait 'autre.m2(id)' pendant que
        // T1 fait o1.m1(1, o2) et T2 fait o2.m1(2, o1), T1 tiendrait o1 en attendant o2 et T2 tiendrait o2 en attendant o1 -> blocage infini !
        this.m2(id);
        for(int i=0;i<m;i++){
            
            System.out.println(id +" m1 "+i);
        }
        System.out.println("end m1");
    }

    public synchronized void m2(int id){

        
        System.out.println("begin m2");
        for(int i=0;i<m;i++){
            
            System.out.println(id+" m2 "+i);
        }
        System.out.println("end m2");
    }
}