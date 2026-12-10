public class Main {

    public static void main(String[] args) throws InterruptedException {
        Donnee donnee = new Donnee();
        Producteur producteur = new Producteur(donnee, 30);

        Consommateur consommateur1 = new Consommateur(donnee, 1, 10);
        Consommateur consommateur2 = new Consommateur(donnee, 2, 10);
        Consommateur consommateur3 = new Consommateur(donnee, 3, 10);

        producteur.start();
        consommateur1.start();
        consommateur2.start();
        consommateur3.start();

        try {
            producteur.join();
            consommateur1.join();
            consommateur2.join();
            consommateur3.join();
        } catch (Exception e) {
            System.out.println("Une erreur est survenue : " + e.getMessage());
        }
        
    }
}
