import java.util.ArrayList;
import java.util.List;

class Main {

    // ⚠️ ATTENTION POUR LE TP NOTÉ : il manque le modificateur 'public' devant 'static void main' !
    // (Toléré uniquement en Java 25 / preview JEP 512, mais sur un JDK 17 ou 21 standard à l'IUT,
    // la JVM refusera de lancer le programme sans 'public static void main(String[] args)').
    static void main(String[] args) throws InterruptedException {
        // Création des 5 ressources partagées (fourchettes)
        List<Fourchette> fourchettes = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            fourchettes.add(new Fourchette());
        }

        // Création du moniteur Table et des 5 threads Philosophe
        Table table = new Table(fourchettes);
        List<Philosophe> philosophes = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            philosophes.add(new Philosophe(i, table));
        }

        // Boucle 1 : démarrage parallèle de tous les threads
        for (Philosophe philosophe : philosophes) {
            philosophe.start();
        }
        // Boucle 2 (séparée !) : attente de la fin des 5 philosophes
        for (Philosophe philosophe : philosophes) {
            philosophe.join();
        }
    }
}
