public class Main 
{

    public static void main(String[] args) throws InterruptedException 
    {
        // Une seule Ressource partagée entre 1 écrivain (Auteur) et 2 lecteurs (Lecteur)
        Ressource ressource = new Ressource("R3.12");
        Auteur    auteur    = new Auteur("Enzo",ressource);
        Lecteur   lecteur1  = new Lecteur("Jean Eude",ressource);
        Lecteur   lecteur2  = new Lecteur("AntoineLaVariable",ressource);

        auteur.start();
        lecteur1.start();
        lecteur2.start();
        
        try {
            auteur.join();
            lecteur1.join();
            lecteur2.join();
        } catch (InterruptedException e) {}
        
    }
}