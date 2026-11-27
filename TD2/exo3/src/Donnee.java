public class Donnee {

    private String data;

    public Donnee() {
        this(null);
    }

    public Donnee(String data) {
        this.data = data;
        System.out.println("DONNEE : génération de données");
    }

    public synchronized void ajouter(String nouvelleDonnee) throws InterruptedException {
        while (data != null) {
            System.out.println("Producteur en attente : une donnée est déjà disponible.");
            wait();
        }

        data = nouvelleDonnee;
        System.out.println("Producteur a ajouté : " + nouvelleDonnee);
        notifyAll();
    }

    public synchronized String recuperer() throws InterruptedException {
        while (data == null) {
            System.out.println("Consommateur en attente : aucune donnée disponible.");
            wait();
        }

        String donneeRecuperee = data;
        data = null;
        notifyAll();
        return donneeRecuperee;
    }
}
