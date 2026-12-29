package metier;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Agence {
    private String nom;
    private Parametres parametres = new Parametres();
    private List<Client> clients = new ArrayList<>();
    private List<Compte> comptes = new ArrayList<>();
    private List<Operation> operations = new ArrayList<>();

    public Agence(String nom) {
        this.nom = nom;
    }

    public void ajouterClient(Client c) {
        for (Client existant : clients) {
            if (existant.getNumero().equals(c.getNumero())) {
                throw new IllegalStateException("Ce numéro de client existe déjà.");
            }
        }
        clients.add(c);
    }

    public Compte ouvrirCompte(Client c, TypeCompte type) {
        Compte compte = (type == TypeCompte.EPARGNE)
                ? new CompteEpargne("EP-" + c.getNumero(), new Date(), 0)
                : new CompteCourant("CC-" + c.getNumero(), new Date(), 0);
        c.ajouterCompte(compte);   // refuse un second compte du même type
        comptes.add(compte);
        return compte;
    }

    public Compte rechercherCompte(String numero) {
        for (Compte compte : comptes) {
            if (compte.getNumero().equalsIgnoreCase(numero)) return compte;
        }
        throw new IllegalArgumentException("Compte introuvable.");
    }

    public void enregistrerOperation(Operation operation) {
        operation.executer(parametres);
        operations.add(operation);
    }

    public List<CompteCourant> listerComptesADecouvert() {
        List<CompteCourant> resultat = new ArrayList<>();
        for (Compte compte : comptes) {
            if (compte instanceof CompteCourant && ((CompteCourant) compte).estADecouvert()) {
                resultat.add((CompteCourant) compte);
            }
        }
        return resultat;
    }

    public long totalDepots(Date jour) {
        long total = 0;
        for (Operation o : operations) {
            if (o instanceof Depot && memeJour(o.getDate(), jour)) total += o.getMontant();
        }
        return total;
    }

    public long totalRetraits(Date jour) {
        long total = 0;
        for (Operation o : operations) {
            if (o instanceof Retrait && memeJour(o.getDate(), jour)) total += o.getMontant();
        }
        return total;
    }

    public long totalGlobal() {
        long total = 0;
        for (Compte compte : comptes) total += compte.getSolde();
        return total;
    }

    public void appliquerInterets(Utilisateur auteur) {
        for (Compte compte : comptes) {
            if (compte instanceof CompteEpargne) {
                long interets = ((CompteEpargne) compte).calculerInterets(parametres);
                if (interets > 0) {
                    enregistrerOperation(new Depot("INT-" + System.nanoTime(),
                            new Date(), interets, auteur, compte));
                }
            }
        }
    }

    private boolean memeJour(Date a, Date b) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.format(a).equals(format.format(b));
    }

    public String getNom() { return nom; }
    public Parametres getParametres() { return parametres; }
    public List<Client> getClients() { return clients; }
    public List<Compte> getComptes() { return comptes; }
        public void chargerCompte(Client client, Compte compte) {
        client.ajouterCompte(compte);
        comptes.add(compte);
    }

    public void chargerOperation(Operation operation, Compte... concernes) {
        operations.add(operation);
        for (Compte compte : concernes) {
            compte.ajouterOperation(operation);
        }
    }
    public List<Operation> getOperations() {
        return operations;
    }
}
