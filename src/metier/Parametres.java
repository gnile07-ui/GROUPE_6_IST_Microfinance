package metier;

public class Parametres {
    private long decouvertMax = 50000;
    private double tauxInteret = 0.05;   // 5 %

    public void modifierDecouvert(long montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Le découvert ne peut pas être négatif.");
        }
        decouvertMax = montant;
    }

    public void modifierTaux(double taux) {
        if (taux < 0) {
            throw new IllegalArgumentException("Le taux ne peut pas être négatif.");
        }
        tauxInteret = taux;
    }

    public long getDecouvertMax() {
        return decouvertMax;
    }

    public double getTauxInteret() {
        return tauxInteret;
    }
}