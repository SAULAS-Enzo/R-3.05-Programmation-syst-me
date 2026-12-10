/**
 * TD1 - Introduction aux Threads en Java.
 *
 * Façon n°1 de créer un thread : hériter de la classe {@link Thread}
 * et redéfinir la méthode {@link Thread#run()}.
 * (Façon n°2 : implémenter l'interface {@link Runnable} et la passer à {@code new Thread(runnable)}).
 */
class Main extends Thread
{

    /**
     * Point d'entrée du thread lorsqu'il est lancé via start().
     * ⚠️ PIÈGE TP : Ne JAMAIS appeler t1.run() directement !
     * Appeler run() exécute la méthode de façon séquentielle dans le thread courant (main),
     * alors que start() demande à l'OS de créer un vrai thread parallèle qui exécutera run().
     */
    @Override
    public void run(){
        // La variable locale 'i' est propre à la pile (stack) de CHAQUE thread : aucun conflit ici.
        for(int i = 0; i<5; i++) {
            // L'ordonnancement par l'OS est non-déterministe : les affichages de t1 et t2 vont s'entrelacer.
            System.out.println(i);

            try {
                // Met en pause le thread courant pendant 1000 ms (1 s).
                // Note : sleep() suspend le thread mais NE libère AUCUN verrou (contrairement à wait()).
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // Levée si un autre thread appelle interrupt() sur ce thread pendant son sommeil.
            }
        }
    }

    public static void main(String[] args)
    {
        // Instanciation des objets Thread (ils ne sont pas encore démarrés : état NEW)
        Main t1 = new Main();
        Main t2 = new Main();

        // Lancement effectif en parallèle (état RUNNABLE)
        t1.start();
        t2.start();

        try {
            // join() bloque le thread 'main' tant que le thread ciblé n'a pas terminé son run().
            // ⚠️ PIÈGE TP : On lance d'abord TOUS les start(), puis on fait TOUS les join().
            // Si on faisait t1.start(); t1.join(); t2.start(); t2.join(); l'exécution redeviendrait séquentielle !
            t1.join();
            t2.join();
        } catch (InterruptedException e) {  }
        

        // Grâce aux join(), cette ligne est garantie de s'afficher APRÈS la fin de t1 et t2.
        System.out.println("Tous les traitement sont finis");
    }
}