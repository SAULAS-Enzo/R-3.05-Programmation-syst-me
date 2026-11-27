import java.util.List;

class Table {

    final List<Fourchette> fourchettes;

    Table(List<Fourchette> fourchettes) {
        if (fourchettes.size() != 5) {
            throw new IllegalArgumentException("La table doit avoir cinq fourchettes.");
        }
        this.fourchettes = List.copyOf(fourchettes);
    }

    synchronized void prendreFourchettes(int numeroPhilosophe)
            throws InterruptedException {
        Fourchette gauche = fourchettes.get(numeroPhilosophe - 1);
        Fourchette droite = fourchettes.get(numeroPhilosophe % fourchettes.size());

        while (!gauche.estDisponible() || !droite.estDisponible()) {
            wait();
        }

        gauche.prendre();
        droite.prendre();
    }

    synchronized void libererFourchettes(int numeroPhilosophe) {
        Fourchette gauche = fourchettes.get(numeroPhilosophe - 1);
        Fourchette droite = fourchettes.get(numeroPhilosophe % fourchettes.size());

        gauche.liberer();
        droite.liberer();
        notifyAll();
    }
}
