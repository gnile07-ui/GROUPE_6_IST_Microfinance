package metier;

import java.util.Date;

public class Retrait extends Operation {
    private Compte compte;

    public Retrait(String reference, Date date, long montant, Utilisateur auteur, Compte compte) {
        super(reference, date, montant, auteur);
        this.compte = compte;
    }

    @Override
    public void executer(Parametres p) {
        compte.debiter(getMontant(), p);   // refusé si la limite est dépassée
        compte.ajouterOperation(this);
    }

    public Compte getCompte() { return compte; }
}