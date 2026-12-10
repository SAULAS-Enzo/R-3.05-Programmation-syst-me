import java.util.HashMap;
import java.util.Map;

/**
 * TD3 - Exercice 1.3 : Entrepôt multi-stocks (ébauche en cours).
 *
 * Idée clé de conception (verrouillage à grain fin) :
 * - Tous les types de pièces ("vis", "boulon", "ecrou") sont insérés dans 'dicoStock' À LA CONSTRUCTION,
 *   AVANT le lancement des threads, et la structure de la Map n'est plus jamais modifiée ensuite (lecture seule).
 * - Il n'y a donc PAS besoin de synchroniser l'entrepôt entier ! Chaque objet {@link Donnee} possède
 *   son propre ReentrantLock : un thread peut ajouter une "vis" pendant qu'un autre retire un "ecrou" en vrai parallèle !
 *   (Note : si de nouveaux types de pièces devaient être ajoutés dynamiquement par les threads, il faudrait une ConcurrentHashMap).
 */
public class Entrepot {
    
    private Map<String, Donnee> dicoStock; 

    public Entrepot(){
        this.dicoStock = new HashMap<String,Donnee>();
        dicoStock.put("vis", new Donnee());
        dicoStock.put("boullon", new Donnee());
        dicoStock.put("ecrou", new Donnee());
    }

    // À compléter pour Q1.3 : public void ajout(String typePiece, String piece) throws InterruptedException
    // -> récupérer le stock avec 'Donnee stock = dicoStock.get(typePiece);' puis appeler 'stock.ajouter(piece);'
    public void ajout(Donnee data){

    }

    // À compléter pour Q1.3 : public String retrait(String typePiece) throws InterruptedException
    // -> 'return dicoStock.get(typePiece).recuperer();'
    //
    // ⚠️ PIÈGE JAVA dans le code commenté ci-dessous :
    // 1. Ne jamais comparer deux String avec '==' (entry.getKey() == objet compare les adresses mémoire !), utiliser '.equals()'.
    // 2. Inutile de parcourir toute la Map avec une boucle for : dicoStock.get(objet) trouve la clé en temps constant O(1) !
    // public Donnee retrait(String objet){
    //     for (Map.Entry<String, Donnee> entry : dicoStock.entrySet()){
    //         if (entry.getKey() == objet){
    //             return entry.getValue();
    //         }
    //     }
    // }

}
