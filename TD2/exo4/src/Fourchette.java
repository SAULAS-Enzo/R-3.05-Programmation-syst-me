/**
 * TD2 - Exercice 4 : Ressource élémentaire du Dîner des Philosophes.
 * Note : Ses méthodes ne sont pas 'synchronized' elles-mêmes car tous les accès
 * sont protégés par le moniteur central de la classe {@link Table}.
 */
class Fourchette {

    boolean prise;

    Fourchette() {
        this.prise = false;
    }

    boolean estDisponible() {
        return !prise;
    }

    void prendre() {
        prise = true;
    }

    void liberer() {
        prise = false;
    }
}
