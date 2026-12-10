public class Executable {
    
    public static void main(String[] args) {
        StationRecharge station = new StationRecharge(2);

        Technicien technicien = new Technicien(station);

        Vehicule v1 = new Vehicule("v1", station);
        Vehicule v2 = new Vehicule("v2", station);
        Vehicule v3 = new Vehicule("v3", station);

        technicien.start();
        v1.start();
        v2.start();
        v3.start();

        try {
            technicien.join();
            v1.join();
            v2.join();
            v3.join();
        } catch (Exception e) {
           System.out.println(">>> Une erreur est survenue : " + e.getMessage());
        }
    }
}
