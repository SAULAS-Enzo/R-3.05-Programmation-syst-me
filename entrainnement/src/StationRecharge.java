import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class StationRecharge {
    private final int capaciteMax;
    private int bornesOccupees = 0;
    private boolean maintenanceEnCours = false;

    // TODO 1 : Déclarer le verrou ReentrantLock et les Conditions nécessaires
    // Indice : Distinguez l'attente des véhicules et l'attente du technicien !
    private ReentrantLock lock = new ReentrantLock();
    private Condition vehiculeCondition = lock.newCondition();
    private Condition techCondition = lock.newCondition();

    public StationRecharge(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    /**
     * Un véhicule attend qu'une borne soit libre ET qu'aucune maintenance ne soit en cours.
     */
    public void brancherVehicule(String nomVehicule) throws InterruptedException {
        lock.lock();
        try{
            while(bornesOccupees >= capaciteMax || maintenanceEnCours){
                System.out.println(nomVehicule + " attend (bornes= " + bornesOccupees + " ou maint = " + maintenanceEnCours + " )");
                vehiculeCondition.await();
            }
            bornesOccupees ++;
            System.out.println(nomVehicule + " se branche (" + bornesOccupees + "/" + capaciteMax + ")");
        }
        finally{
            lock.unlock();
        }
    }

    /**
     * Un véhicule libère sa borne et prévient qui de droit.
     */
    public void debrancherVehicule(String nomVehicule) {
        lock.lock();
        try {
            System.out.println(nomVehicule + " se débranche !");
            bornesOccupees --;
            if(maintenanceEnCours) {
                techCondition.signal();
            }
            else{
                vehiculeCondition.signal();
            }
            
        } finally {
            lock.unlock();
        }
        
    }

    /**
     * Le technicien bloque les nouvelles arrivées et attend que la station se vide.
     */
    public void demarrerMaintenance() throws InterruptedException {
        // TODO 4 : Passer maintenanceEnCours à true, attendre que bornesOccupees == 0.
        lock.lock();
        try{
            maintenanceEnCours = true;
            while (bornesOccupees != 0) {
                System.out.println("Le technicien attend qu'auncune borne ne soit occupée");
                techCondition.await();
            }
            System.out.println("Maintenace en cours ...");
        }
        finally {
            lock.unlock();
        }
    }

    /**
     * Le technicien termine son intervention et libère l'accès aux véhicules.
     */
    public void terminerMaintenance() {
        lock.lock();
        try {
            System.out.println("Maintenance terminée !");
            maintenanceEnCours = false;
            vehiculeCondition.signalAll();
        } finally {

            lock.unlock();
        }
    }
}