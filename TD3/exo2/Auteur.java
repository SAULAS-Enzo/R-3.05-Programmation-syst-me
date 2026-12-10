import java.util.Random;

/**
 * TD3 - Exercice 2 : Thread Écrivain (Auteur) modifiant la ressource en exclusion mutuelle totale.
 */
public class Auteur extends Thread{

    private Ressource ressource;
    private Random random;
    private String nom;

    public Auteur(String nom, Ressource ressource){
        this.nom = nom;
        this.ressource = ressource;
        this.random = new Random();
    }

    @Override
    public void run(){
        for (int i=0; i<10; i++){
            // Accès protégé par rwLock.writeLock() -> attend la fin des lectures en cours et bloque toute nouvelle lecture
            ressource.ecrire(String.valueOf(i));
            System.out.println(this.nom + " écrit " + i);

            int temps = random.nextInt(1000);

            try{
                Thread.sleep(temps);
            }
            catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }
}
