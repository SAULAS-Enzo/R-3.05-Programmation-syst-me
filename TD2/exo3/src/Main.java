public class Main {

    public static void main(String[] args) throws InterruptedException {
        Donnee donnee = new Donnee();
        Producteur producteur = new Producteur(donnee, 30);

        // ⚠️ ATTENTION BLOCAGE INFINI ICI :
        // Le producteur ne produit que 30 messages au total, alors que les 3 consommateurs
        // attendent 10 + 10 + 100 = 120 messages !
        // Après les 30 premiers retraits, au moins consommateur3 restera bloqué pour toujours dans wait(),
        // et le programme ne se terminera jamais sur join().
        // => Pour que le programme termine proprement : total produit == total consommé (ex. 10 pour consommateur3).
        Consommateur consommateur1 = new Consommateur(donnee, 1, 10);
        Consommateur consommateur2 = new Consommateur(donnee, 2, 10);
        Consommateur consommateur3 = new Consommateur(donnee, 3, 100);

        producteur.start();
        consommateur1.start();
        consommateur2.start();
        consommateur3.start();

        producteur.join();
        consommateur1.join();
        consommateur2.join();
        consommateur3.join();
    }
}
