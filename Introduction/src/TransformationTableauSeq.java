public class TransformationTableauSeq {
    private static final int TAILLE = 100000000;
    
    /**
    * Génération d’un grand tableau de données
    */
    private static double[] genererTableau() {
        double[] tab = new double[TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            tab[i] = Math.random() * 100;
        }
        return tab;
    }

    /**
    * @param tab tableau a modifié
    * @param debut indice de debut du calcul
    * @param fin indice de fin du calcul
    */
    public static void calculLourd(double[] tab, int debut, int fin) {
        for (int i = debut; i < fin; i++) {
            tab[i] = Math.sqrt(tab[i]) * Math.sin(tab[i]) + Math.pow(tab[i], 1.2);
       }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Génération du tableau de " + (TAILLE / 1000000) + "millions de cases...");
        
        double[] donnees = genererTableau();
        
        // Pour mesurer le temps d’execution
        long debutSeq = System.currentTimeMillis();
        calculLourd(donnees, 0, TAILLE);
        long finSeq = System.currentTimeMillis();
        
        System.out.println("Temps Séquentiel : " + (finSeq - debutSeq) + " ms");
    }
}