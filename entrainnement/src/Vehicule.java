import java.util.Random;

public class Vehicule extends Thread {
    
    private StationRecharge station;
    private String nom;
    private Random random;

    Vehicule(String nom, StationRecharge station) {
        this.nom = nom;
        this.station = station;
        random = new Random();
    }

    @Override
    public void run() {
        System.out.println("La voiture "+ this.nom+" se rend à la station");

        try {
            station.brancherVehicule(nom);

            Thread.sleep(random.nextInt(1000));

            station.debrancherVehicule(nom);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("\nFin du thread, erreur : " + e.getMessage());
            return ;
        }

    }
    
}
