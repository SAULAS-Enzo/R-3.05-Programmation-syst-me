import java.util.Random;

public class Technicien extends Thread {

    private  StationRecharge station;
    private Random random;

    Technicien(StationRecharge station){
        this.station = station;
        this.random = new Random();
    }

    @Override
    public void run() {
        try {
            station.demarrerMaintenance();
            Thread.sleep(random.nextInt(5000));
            station.terminerMaintenance();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Fin du thread, erreur : " + e.getMessage());
            return ;
        }
    }
    
}
