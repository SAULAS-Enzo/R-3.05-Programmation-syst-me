/**
 * Thread Consommateur : retire et affiche 'nombreConsommations' messages depuis l'objet partagé Donnee.
 */
public class Consommateur extends Thread {

    private final Donnee donnee;
    private final int numero;
    private final int nombreConsommations;

    public Consommateur(Donnee donnee) {
        this(donnee, 0, 10);
    }

    public Consommateur(Donnee donnee, int numero, int nombreConsommations) {
        this.donnee = donnee;
        this.numero = numero;
        this.nombreConsommations = nombreConsommations;
    }

    @Override
    public void run() {
        System.out.println(">>> Consommateur " + this.numero+" run");
        for (int i = 0; i < nombreConsommations; i++) {
            try {
                // Appel potentiellement bloquant (wait) si aucune donnée n'est disponible
                String donneeRecuperee = donnee.recuperer();
                String nom = numero == 0 ? "Consommateur" : "Consommateur " + numero;
                System.out.println(nom + " a retiré : " + donneeRecuperee);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return ;
            }
        }
    }
}
