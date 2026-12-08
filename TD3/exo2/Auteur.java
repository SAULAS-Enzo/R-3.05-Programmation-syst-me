import java.util.Random;

public class Auteur extends Thread{

    private Ressource ressource;
    private Random random;
    private String nom;

    public Auteur(String nom, Ressource ressource){
        this.nom = nom;
        this.ressource = ressource;
        this.random = new Random();
    }

    public void run(){
        for (int i=0; i<10; i++){
            ressource.ecrire(String.valueOf(i));
            System.out.println(this.nom + " écrit " + i);

            int temps = random.nextInt(1000);

            try{
                Thread.sleep(temps);
            }
            catch (InterruptedException e){
                e.getMessage();
            }
        }
    }
}
