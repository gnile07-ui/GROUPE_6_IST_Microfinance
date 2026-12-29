package metier;

import java.util.Date;

public class CompteEpargne extends Compte {
    public CompteEpargne(String numero, Date dateOuverture, long solde) {
        super(numero, dateOuverture, solde);
    }

    @Override
    public boolean peutDebiter(long montant, Parametres p) {
        return montant <= getSolde();
    }

    public long calculerInterets(Parametres p) {
        return Math.round(getSolde() * p.getTauxInteret());
    }
}