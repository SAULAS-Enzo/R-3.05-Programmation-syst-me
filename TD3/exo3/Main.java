package TD3.exo3;

public class Main {

    public static void main(String[] args) 
    {
        Aeroport charleDeGaulle = new Aeroport("Charle de Gaulle");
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
