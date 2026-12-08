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

    public void run(){
        for (int i=0; i<10; i++){
            this.livre = ressource.lire(i);
            System.out.println(this.nom + " a lu : "+livre);
        }
    }
}
