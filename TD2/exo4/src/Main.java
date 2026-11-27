import java.util.ArrayList;
import java.util.List;

class Main {

    static void main(String[] args) throws InterruptedException {
        List<Fourchette> fourchettes = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            fourchettes.add(new Fourchette());
        }

        Table table = new Table(fourchettes);
        List<Philosophe> philosophes = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            philosophes.add(new Philosophe(i, table));
        }

        for (Philosophe philosophe : philosophes) {
            philosophe.start();
        }
        for (Philosophe philosophe : philosophes) {
            philosophe.join();
        }
    }
}
