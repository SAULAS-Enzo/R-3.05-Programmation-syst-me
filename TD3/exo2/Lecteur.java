/**
 * TD3 - Exercice 2 : Thread Lecteur consultant la ressource partagée en parallèle d'autres lecteurs.
 */
public class Lecteur extends Thread
{

    private String livre;
    private Ressource ressource;
    private String nom;

    public Lecteur(String nom, Ressource ressource)
    {
        this.nom = nom;
        this.livre = "R3.12";
        this.ressource = ressource;
    }

    @Override
    public void run(){
        for (int i=0; i<10; i++){
            // Accès protégé par rwLock.readLock() -> n'empêche pas les autres Lecteur de lire simultanément
            this.livre = ressource.lire(i);
            System.out.println(this.nom + " a lu : "+livre);
        }
    }
}
