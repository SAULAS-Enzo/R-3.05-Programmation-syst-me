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
