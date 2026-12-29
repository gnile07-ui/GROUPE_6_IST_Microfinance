package metier;

import java.util.Date;

public abstract class Operation {
    private String reference;
    private Date date;
    private long montant;
    private Utilisateur auteur;   // association Utilisateur - Operation

    public Operation(String reference, Date date, long montant, Utilisateur auteur) {
        this.reference = reference;
        this.date = date;
        this.montant = montant;
        this.auteur = auteur;
    }

    public abstract void executer(Parametres p);

    public String getReference() { return reference; }
    public Date getDate() { return date; }
    public long getMontant() { return montant; }
    public Utilisateur getAuteur() { return auteur; }
}