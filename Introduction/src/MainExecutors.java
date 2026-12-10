// src : https://www.youtube.com/watch?v=gYkgvTYSHM8

import java.util.concurrent.Executors;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;


/*
    interface Executors : 
        - newSingleThreadExecutor()   -> creation de 1 thread pour 1 tache
        - newCachedThreadPool()       -> creation d'un nombre de threads dynamique
        - newFixedThreadPool()        -> créer un nombre fixe de threads

    interface Future : 
        - isDone()              -> indique si le traitement est fini
        - isCancelled()         -> indique si le traitement a été annulé
        - get()                 -> récupérer ce que le traitement a renvoyé
        - cancel()              -> annuler le traitement
 */
/**
 * Exemple d'utilisation des Pools de Threads (ExecutorService) et des résultats asynchrones (Future).
 *
 * Intérêt (vu au bilan du TD1) : créer et détruire des threads système a un coût (overhead).
 * Un ExecutorService réutilise un pool (réservoir) de threads existants pour exécuter plusieurs tâches.
 */
public class MainExecutors {

    public static void main(String[] args) {

        // Création d'un pool de 4 threads réutilisables (idéal pour borner l'utilisation CPU)
        // Astuce TP : on utilise souvent Runtime.getRuntime().availableProcessors() pour adapter au CPU.
        ExecutorService ex = Executors.newFixedThreadPool(4);
        // ExecutorService ex = Executors.newCachedThreadPool(); // Crée des threads à la demande, les recycle après 60s d'inactivité
        // Executor ex = Executors.newSingleThreadExecutor();    // 1 seul thread : les tâches s'exécutent l'une après l'autre (FIFO)


        // Définition d'une tâche via l'interface fonctionnelle Runnable (expression lambda, ne renvoie rien)
        Runnable task1 = () -> 
        {
            for (int i = 0; i < 5; i++){
                System.out.println(i);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) { }
            }
        };

        Runnable task2 = () -> 
        {
            for (int i = 5; i < 9; i++){
                System.out.println(i);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) { }
            }
        };

        // execute() lance un Runnable sans retour ("fire and forget")
        // ex.execute(task1);
        // ex.execute(task2);

        // submit() soumet la tâche au pool et renvoie un objet Future permettant de suivre sa progression
        // Future<?> fut1 = ex.submit(task1);
        // Future<?> fut2 = ex.submit(task2);

        // Ici, submit(Runnable, T result) renvoie la valeur fournie lorsque la tâche se termine avec succès.
        // (Pour une tâche qui calcule et retourne directement une valeur, on utilise Callable<T> au lieu de Runnable).
        Future<String> fut1 = ex.submit(task1, "Je suis la tâche 1, j'ai fini");
        Future<String> fut2 = ex.submit(task2, "Je suis la tâche 2, j'ai fini");


        // Attente active temporisée (polling) tant que l'une des deux tâches n'est pas terminée.
        // Note : appeler directement fut1.get() puis fut2.get() bloquerait aussi le main sans boucle while (équivalent de join()).
        while(!fut1.isDone() || !fut2.isDone()) {
            System.out.println("On attend ...");
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) { }
        }

        /* if(fut1.isDone() && fut2.isDone()) {
            System.out.println("Tous s'est terminé !");
        } */

       // Récupération des résultats via Future.get() (bloquant si la tâche n'est pas finie)
       if (fut1.isDone()) {
            try {
                System.out.println(fut1.get());
            } catch (Exception e) { }
       }
       if (fut2.isDone()) {
            try {
                System.out.println(fut2.get());
            } catch (Exception e) { }
       }

        // ⚠️ INDISPENSABLE : ferme le pool (n'accepte plus de nouvelles tâches et arrête les threads une fois finis).
        // Sans shutdown(), les threads du pool restent en attente et le programme Java ne se termine jamais !
        ex.shutdown();

        /*
        Avec Executor ex = Executors.newSingleThreadExecutor();
        Output : 
        0
        1
        2
        3
        4
        5
        7
        8

        Avec ExecutorService ex = Executors.newCachedThreadPool();
        Output : 
        0
        5
        1
        6
        7
        2
        8
        3
        4

        Ordre asynchorne : parrallèle 

        Avec l'interface Future : 
        5
        0
        On attend ...
        On attend ...
        1
        6
        On attend ...
        2
        On attend ...
        7
        On attend ...
        3
        8
        On attend ...
        On attend ...
        4
        On attend ...
        On attend ...
        Tous s'est terminé !
         */

    }
    
}
