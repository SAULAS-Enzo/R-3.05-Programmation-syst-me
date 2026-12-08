package TD3.exo3;

import java.util.concurrent.locks.ReentrantLock;

public class Avion extends Thread {
    
    private String nom;
    private ReentrantLock lock;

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
