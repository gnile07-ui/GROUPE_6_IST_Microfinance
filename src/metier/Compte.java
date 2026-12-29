package metier;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class Compte {
    private String numero;
    private Date dateOuverture;
    private long solde;
    private List<Operation> operations = new ArrayList<>();

    public Compte(String numero, Date dateOuverture, long solde) {
        this.numero = numero;
        this.dateOuverture = dateOuverture;
        this.solde = solde;
    }

    public void crediter(long montant) {
        verifierMontant(montant);
        solde += montant;
    }

    public void debiter(long montant, Parametres p) {
        verifierMontant(montant);
        if (!peutDebiter(montant, p)) {
            throw new IllegalStateException("Limite autorisée dépassée.");
        }
        solde -= montant;
    }

    private void verifierMontant(long montant) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif.");
        }
    }

    public abstract boolean peutDebiter(long montant, Parametres p);

    public void ajouterOperation(Operation operation) {
        operations.add(operation);
    }

    public List<Operation> getOperations(Date debut, Date fin) {
        List<Operation> resultat = new ArrayList<>();
        for (Operation o : operations) {
            if (!o.getDate().before(debut) && !o.getDate().after(fin)) {
                resultat.add(o);
            }
        }
        return resultat;
    }

    public String getNumero() { return numero; }
    public Date getDateOuverture() { return dateOuverture; }
    public long getSolde() { return solde; }
}