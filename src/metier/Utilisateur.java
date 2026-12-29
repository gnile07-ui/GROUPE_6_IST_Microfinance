package metier;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public abstract class Utilisateur {
    private String identifiant;
    private String motDePasse;   // empreinte SHA-256, comme dans la base
    private String nom;

    public Utilisateur(String identifiant, String motDePasse, String nom) {
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
        this.nom = nom;
    }

    public boolean verifierMotDePasse(String saisie) {
        return motDePasse.equals(empreinte(saisie));
    }

    private static String empreinte(String texte) {
        try {
            byte[] octets = MessageDigest.getInstance("SHA-256")
                    .digest(texte.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultat = new StringBuilder();
            for (byte octet : octets) {
                resultat.append(String.format("%02x", octet));
            }
            return resultat.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible.", e);
        }
    }

    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
}
