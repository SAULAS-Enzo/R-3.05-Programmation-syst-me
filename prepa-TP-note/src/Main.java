import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Partie B : Programme principal de simulation du garage multi-spécialités.
 */
public class Main {

    /**
     * Génère un ensemble aléatoire non vide contenant entre 1 et 3 TypePanne distincts.
     */
    private static Set<TypePanne> genererPannesAleatoires() {
        List<TypePanne> toutesLesPannes = new ArrayList<>(Arrays.asList(TypePanne.values()));
        Collections.shuffle(toutesLesPannes, ThreadLocalRandom.current());

        int nbPannes = ThreadLocalRandom.current().nextInt(1, toutesLesPannes.size() + 1); // 1 à 3 pannes
        Set<TypePanne> selection = EnumSet.noneOf(TypePanne.class);
        for (int i = 0; i < nbPannes; i++) {
            selection.add(toutesLesPannes.get(i));
        }
        return selection;
    }

    public static void main(String[] args) throws InterruptedException {
        // 1. Création de l'atelier avec une capacité d'accueil de 3 places
        AtelierGarage atelier = new AtelierGarage(3);

        List<Thread> personnel = new ArrayList<>();

        // 2. Démarrage des 2 diagnosticiens
        for (int i = 1; i <= 2; i++) {
            String nom = "Diag-" + i;
            Thread tDiag = new Thread(new Diagnosticien(nom, atelier), nom);
            personnel.add(tDiag);
            tDiag.start();
        }

        // 3. Démarrage des 3 spécialistes (1 par TypePanne)
        for (TypePanne type : TypePanne.values()) {
            Thread tSpec = new Thread(new Specialiste(type, atelier), "Spec-" + type);
            personnel.add(tSpec);
            tSpec.start();
        }

        // 4. Lancement de 10 voitures (clients concurrents), dont 3 clients pressés utilisant tenterDepotRapide
        List<Thread> clients = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            final int num = i;
            final boolean clientPresse = (i == 4 || i == 7 || i == 10); // 3 voitures sur 10 en dépôt rapide

            Thread tClient = new Thread(() -> {
                Voiture voiture = new Voiture("Voiture-" + num, genererPannesAleatoires());
                if (clientPresse) {
                    atelier.tenterDepotRapide(voiture);
                } else {
                    try {
                        atelier.deposerVoitureAccueil(voiture);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "Client-" + num);

            clients.add(tClient);
            tClient.start();
        }

        // 5. Attente que les 10 clients aient déposé leur voiture (ou soient repartis si pressés)
        for (Thread tClient : clients) {
            tClient.join();
        }

        // Laisse le temps aux diagnosticiens et spécialistes de traiter toutes les voitures acceptées
        Thread.sleep(2500);

        // 6. Fermeture propre du garage : interruption des boucles while(!isInterrupted()) du personnel
        System.out.println("\n--- Fermeture du garage ---");
        for (Thread tEmploye : personnel) {
            tEmploye.interrupt();
        }
        for (Thread tEmploye : personnel) {
            tEmploye.join();
        }
        System.out.println("--- Garage fermé proprement ---");
    }
}
