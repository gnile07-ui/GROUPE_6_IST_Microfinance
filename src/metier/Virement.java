package metier;

import java.util.Date;

public class Virement extends Operation {
    private Compte source;
    private Compte destination;

    public Virement(String reference, Date date, long montant, Utilisateur auteur,
                    Compte source, Compte destination) {
        super(reference, date, montant, auteur);
        this.source = source;
        this.destination = destination;
    }

    @Override
    public void executer(Parametres p) {
        if (source.getNumero().equals(destination.getNumero())) {
            throw new IllegalArgumentException("Les deux comptes doivent être différents.");
        }
        source.debiter(getMontant(), p);   // refusé ici si la limite est dépassée
        destination.crediter(getMontant());
        source.ajouterOperation(this);
        destination.ajouterOperation(this);
    }

    public Compte getSource() { return source; }
    public Compte getDestination() { return destination; }
} 
