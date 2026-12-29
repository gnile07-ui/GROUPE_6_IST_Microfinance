package metier;

import java.util.Date;

public class Depot extends Operation {
    private Compte compte;

    public Depot(String reference, Date date, long montant, Utilisateur auteur, Compte compte) {
        super(reference, date, montant, auteur);
        this.compte = compte;
    }

    @Override
    public void executer(Parametres p) {
        compte.crediter(getMontant());
        compte.ajouterOperation(this);
    }

    public Compte getCompte() { return compte; }
}
