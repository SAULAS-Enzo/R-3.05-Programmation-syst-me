package TD3.exo3;

public class Main {

    public static void main(String[] args) 
    {
        Aeroport charleDeGaulle = new Aeroport("Charle de Gaulle");
        // Selon l'énoncé du TD3 Exo 3 : l'aéroport dispose d'une UNIQUE piste partagée entre tous les avions.
        // Chaque Avion doit donc recevoir la MÊME référence de Piste dans son constructeur (ex. new Avion("A380", piste090, true))
        // afin d'appeler piste.demanderAtterrissage() ou piste.demanderDecollage() dans sa méthode run().
        Piste piste090 = new Piste("090");
        Piste piste270 = new Piste("270");

        Avion a380 = new Avion("A380");
        Avion b787 = new Avion("B787");
        Avion beluga = new Avion("Beluga");

        a380.start();
        b787.start();
        beluga.start();

        try {
            a380.join();
            b787.join();
            beluga.join();
        } catch (Exception e) {}

    }
    
}
