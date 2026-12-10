public class Main {

    public static void main(String[] args) throws InterruptedException {
        Donnee donnee = new Donnee();
        // Équilibre respecté ici : 3 producteurs * 10 messages = 30 produits,
        // et 3 consommateurs * 10 messages = 30 consommés -> terminaison propre garantie !
        Producteur[] producteurs = {
            new Producteur(donnee, 1, 10),
            new Producteur(donnee, 2, 10),
            new Producteur(donnee, 3, 10)
        };

        Consommateur consommateur1 = new Consommateur(donnee, 1, 10);
        Consommateur consommateur2 = new Consommateur(donnee, 2, 10);
        Consommateur consommateur3 = new Consommateur(donnee, 3, 10);

        // Démarrage simultané des 6 threads
        for (Producteur producteur : producteurs) {
            producteur.start();
        }
        consommateur1.start();
        consommateur2.start();
        consommateur3.start();

        // Attente de la terminaison des 6 threads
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
