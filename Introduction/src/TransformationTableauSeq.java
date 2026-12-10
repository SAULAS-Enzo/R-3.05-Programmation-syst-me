/**
 * TD1 - Exercice 2 : Parallélisation d'un calcul indépendant sur un grand tableau (Data Parallelism).
 *
 * Principe clé pour le TP noté :
 * - Ici, chaque case tab[i] est calculée indépendamment des autres cases.
 * - Pour paralléliser avec P threads (ex. P = 4 ou P = Runtime.getRuntime().availableProcessors()) :
 *   1. On découpe le tableau en P tranches disjointes [debut, fin[ :
 *      int tailleTranche = TAILLE / nbThreads;
 *      int debut = id * tailleTranche;
 *      int fin = (id == nbThreads - 1) ? TAILLE : debut + tailleTranche; // Le dernier thread prend le reste !
 *   2. Tous les threads partagent la MÊME référence 'donnees' en mémoire (tas / heap),
 *      mais comme leurs intervalles [debut, fin[ ne se chevauchent pas, il n'y a AUCUN conflit d'accès :
 *      => PAS BESOIN de 'synchronized' (qui détruirait le parallélisme) !
 *   3. On lance tous les threads dans une 1ère boucle (start()), puis on les attend dans une 2ème boucle (join()).
 */
public class TransformationTableauSeq {
    private static final int TAILLE = 100000000;
    
    /**
    * Génération d’un grand tableau de données
    */
    private static double[] genererTableau() {
        double[] tab = new double[TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            // Astuce perf en parallèle : Math.random() utilise un générateur synchronisé global ;
            // dans plusieurs threads, préférer ThreadLocalRandom.current().nextDouble() * 100.
            tab[i] = Math.random() * 100;
        }
        return tab;
    }

    /**
    * Applique un calcul intensif en CPU sur la tranche [debut, fin[ du tableau.
    * Cette méthode est déjà prête à être appelée par plusieurs threads sur des tranches distinctes !
    *
    * @param tab tableau à modifier (partagé dans le tas entre les threads)
    * @param debut indice de début du calcul (inclus)
    * @param fin indice de fin du calcul (exclus)
    */
    public static void calculLourd(double[] tab, int debut, int fin) {
        for (int i = debut; i < fin; i++) {
            tab[i] = Math.sqrt(tab[i]) * Math.sin(tab[i]) + Math.pow(tab[i], 1.2);
       }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Génération du tableau de " + (TAILLE / 1000000) + "millions de cases...");
        
        double[] donnees = genererTableau();
        
        // Pour mesurer le temps d’execution (ne mesurer QUE le calcul, après génération, et inclure start() + join() en parallèle)
        long debutSeq = System.currentTimeMillis();
        calculLourd(donnees, 0, TAILLE);
        long finSeq = System.currentTimeMillis();
        
        System.out.println("Temps Séquentiel : " + (finSeq - debutSeq) + " ms");
    }
}