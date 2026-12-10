import java.util.Random;

/**
 * TD3 - Exercice 1 : Thread Producteur numéroté déposant des messages dans Donnee (protégée par Lock/Condition).
 */
public class Producteur extends Thread {

    private final Donnee donnee;
    private final Random random;
    private final int nombreProductions;
    private final int numero;

    public Producteur(Donnee donnee) {
        this(donnee, 1, 10);
    }

    public Producteur(Donnee donnee, int nombreProductions) {
        this(donnee, 1, nombreProductions);
    }

    public Producteur(Donnee donnee, int numero, int nombreProductions) {
        this.donnee = donnee;
        this.random = new Random();
        this.numero = numero;
        this.nombreProductions = nombreProductions;
    }

    @Override
    public void run() {
        System.out.println(">>> Producteur " + numero + " run");
        for (int i = 1; i <= nombreProductions; i++) {
            try {
                // Identifie clairement quel producteur a créé quel message
                donnee.ajouter("Message_" + numero + "_" + i);
                Thread.sleep(random.nextInt(50));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
