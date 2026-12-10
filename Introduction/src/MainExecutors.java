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
public class MainExecutors {

    public static void main(String[] args) {

        ExecutorService ex = Executors.newFixedThreadPool(4);
        // ExecutorService ex = Executors.newCachedThreadPool();
        // Executor ex = Executors.newSingleThreadExecutor();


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

        // ex.execute(task1);
        // ex.execute(task2);

        // Future<?> fut1 = ex.submit(task1);
        // Future<?> fut2 = ex.submit(task2);

        Future<String> fut1 = ex.submit(task1, "Je suis la tâche 1, j'ai fini");
        Future<String> fut2 = ex.submit(task2, "Je suis la tâche 2, j'ai fini");


        while(!fut1.isDone() || !fut2.isDone()) {
            System.out.println("On attend ...");
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) { }
        }

        /* if(fut1.isDone() && fut2.isDone()) {
            System.out.println("Tous s'est terminé !");
        } */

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
