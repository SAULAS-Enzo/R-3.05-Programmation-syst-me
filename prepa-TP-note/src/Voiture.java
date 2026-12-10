import java.util.*;

enum TypePanne { MECANIQUE, ELECTRONIQUE, CARROSSERIE }

class Voiture {
    private final String id;
    private final Set<TypePanne> pannes;
    private int pannesRestantes;

    public Voiture(String id, Set<TypePanne> pannes) {
        this.id = id;
        this.pannes = EnumSet.copyOf(pannes);
        this.pannesRestantes = pannes.size();
    }

    public String getId() { return id; }
    public Set<TypePanne> getPannes() { return pannes; }

    // Appelée par un spécialiste une fois sa réparation effectuée
    public synchronized boolean validerReparation(TypePanne type) {
        pannesRestantes--;
        return pannesRestantes == 0;
    }
}