import java.util.List;

/**
 * TD2 - Exercice 4 : Moniteur central coordonnant les 5 fourchettes du Dîner des Philosophes.
 *
 * Pourquoi cette implémentation ÉVITE le Deadlock (interblocage) ?
 * - Le piège classique est que chaque philosophe prenne sa fourchette gauche, puis attende sa fourchette droite :
 *   si les 5 le font en même temps, tout le monde attend indéfiniment (deadlock circulaire) !
 * - Ici, un philosophe teste et prend ses DEUX fourchettes de façon ATOMIQUE sous le verrou de Table :
 *   si l'une des deux n'est pas libre, il n'en prend AUCUNE et s'endort dans wait().
 *   Ainsi, un philosophe affamé ne bloque jamais une fourchette inutilement !
 */
class Table {

    final List<Fourchette> fourchettes;

    Table(List<Fourchette> fourchettes) {
        if (fourchettes.size() != 5) {
            throw new IllegalArgumentException("La table doit avoir cinq fourchettes.");
        }
        this.fourchettes = List.copyOf(fourchettes);
    }

    /**
     * Acquisition atomique des deux fourchettes adjacentes au philosophe (numéroté de 1 à 5).
     */
    synchronized void prendreFourchettes(int numeroPhilosophe)
            throws InterruptedException {
        Fourchette gauche = fourchettes.get(numeroPhilosophe - 1);
        // Modulo 5 permet de boucler circulairement : pour le philosophe 5, 5 % 5 = indice 0
        Fourchette droite = fourchettes.get(numeroPhilosophe % fourchettes.size());

        // Tant que les DEUX fourchettes ne sont pas simultanément disponibles, on attend en relâchant le verrou
        while (!gauche.estDisponible() || !droite.estDisponible()) {
            wait();
        }

        // Les deux fourchettes sont libres et nous détenons l'accès exclusif : on les réserve toutes les deux
        gauche.prendre();
        droite.prendre();
    }

    /**
     * Libération simultanée des deux fourchettes et réveil des philosophes voisins en attente.
     */
    synchronized void libererFourchettes(int numeroPhilosophe) {
        Fourchette gauche = fourchettes.get(numeroPhilosophe - 1);
        Fourchette droite = fourchettes.get(numeroPhilosophe % fourchettes.size());

        gauche.liberer();
        droite.liberer();
        // Réveille tous les philosophes endormis pour qu'ils revérifient leurs deux fourchettes
        notifyAll();
    }
}
