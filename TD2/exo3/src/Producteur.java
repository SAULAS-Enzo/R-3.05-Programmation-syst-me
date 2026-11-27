import java.util.Random;

public class Producteur extends Thread {

    private final Donnee donnee;
    private final Random random;
    private final int nombreProductions;

    public Producteur(Donnee donnee) {
        this(donnee, 10);
    }

    public Producteur(Donnee donnee, int nombreProductions) {
        this.donnee = donnee;
        this.random = new Random();
        this.nombreProductions = nombreProductions;
    }

    @Override
    public void run() {
        System.out.println(">>> Producteur 1 run");
        for (int i = 1; i <= nombreProductions; i++) {
            try {
                donnee.ajouter("Message_" + i);
                Thread.sleep(random.nextInt(50));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
