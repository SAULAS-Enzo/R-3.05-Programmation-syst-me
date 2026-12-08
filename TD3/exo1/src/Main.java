public class Main {

    public static void main(String[] args) throws InterruptedException {
        Donnee donnee = new Donnee();
        Producteur[] producteurs = {
            new Producteur(donnee, 1, 10),
            new Producteur(donnee, 2, 10),
            new Producteur(donnee, 3, 10)
        };

        Consommateur consommateur1 = new Consommateur(donnee, 1, 10);
        Consommateur consommateur2 = new Consommateur(donnee, 2, 10);
        Consommateur consommateur3 = new Consommateur(donnee, 3, 10);

        for (Producteur producteur : producteurs) {
            producteur.start();
        }
        consommateur1.start();
        consommateur2.start();
        consommateur3.start();

        for (Producteur producteur : producteurs) {
            producteur.join();
        }

        try {
            consommateur1.join();
            consommateur2.join();
            consommateur3.join();
        } catch (InterruptedException e) {}
        
    }
}
