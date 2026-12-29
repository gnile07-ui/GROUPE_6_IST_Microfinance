package metier;

import java.util.Date;

public class CompteCourant extends Compte {
    public CompteCourant(String numero, Date dateOuverture, long solde) {
        super(numero, dateOuverture, solde);
    }

    @Override
    public boolean peutDebiter(long montant, Parametres p) {
        return montant <= getSolde() + p.getDecouvertMax();
    }

    public boolean estADecouvert() {
        return getSolde() < 0;
    }
}
