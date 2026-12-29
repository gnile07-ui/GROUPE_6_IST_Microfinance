package metier;

import java.util.ArrayList;
import java.util.List;

public class Client {
    private String numero;
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;
    private TypePiece typePiece;
    private String numeroPiece;
    private List<Compte> comptes = new ArrayList<>();   // association Client - Compte

    public Client(String numero, String nom, String prenom, String telephone,
                  String adresse, TypePiece typePiece, String numeroPiece) {
        this.numero = numero;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresse = adresse;
        this.typePiece = typePiece;
        this.numeroPiece = numeroPiece;
    }

    public boolean possedeCompte(TypeCompte type) {
        for (Compte compte : comptes) {
            if (type == TypeCompte.EPARGNE && compte instanceof CompteEpargne) return true;
            if (type == TypeCompte.COURANT && compte instanceof CompteCourant) return true;
        }
        return false;
    }

    public void ajouterCompte(Compte compte) {
        TypeCompte type = (compte instanceof CompteEpargne)
                ? TypeCompte.EPARGNE : TypeCompte.COURANT;
        if (possedeCompte(type)) {
            throw new IllegalStateException("Ce client a déjà un compte de ce type.");
        }
        comptes.add(compte);
    }

    public void modifierCoordonnees(String telephone, String adresse) {
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public String getNumero() { 
        return numero; 
    }
    public String getNom() { 
        return nom; 
    }
    public String getPrenom() { 
        return prenom;
    }
    public String getTelephone() { 
        return telephone; 
    }
    public String getAdresse() { 
        return adresse; 
    }
    public TypePiece getTypePiece() { 
        return typePiece; 
    }
    public String getNumeroPiece() {
        return numeroPiece; 
    }
}