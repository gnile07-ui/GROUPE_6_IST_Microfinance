package dao;

import java.io.IOException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import metier.*;

public class DonneesDao {
    private final Map<String, Utilisateur> users = new HashMap<>();

    public Agence charger() throws SQLException, IOException {
        Agence a = new Agence("Agence principale");
        Map<String, Client> clients = new HashMap<>();
        Map<String, Compte> comptes = new HashMap<>();
        try (Connection c = Connexion.ouvrir()) {
            lire(c, "parametres", r -> {
                a.getParametres().modifierDecouvert(r.getLong(2));
                a.getParametres().modifierTaux(r.getDouble(3));
            });
            lire(c, "utilisateur", r -> users.put(r.getString(1), r.getString(4).equals("AGENT")
                    ? new AgentGuichetier(r.getString(1), r.getString(2), r.getString(3))
                    : new ResponsableAgence(r.getString(1), r.getString(2), r.getString(3))));
            lire(c, "client", r -> {
                Client cl = new Client(r.getString(1), r.getString(2), r.getString(3), r.getString(4),
                        r.getString(5), TypePiece.valueOf(r.getString(6)), r.getString(7));
                a.ajouterClient(cl);
                clients.put(cl.getNumero(), cl);
            });
            lire(c, "compte", r -> {
                Compte co = r.getString(3).equals("EPARGNE")
                        ? new CompteEpargne(r.getString(1), r.getDate(4), r.getLong(5))
                        : new CompteCourant(r.getString(1), r.getDate(4), r.getLong(5));
                a.chargerCompte(clients.get(r.getString(2)), co);
                comptes.put(co.getNumero(), co);
            });
            lire(c, "operation ORDER BY date_operation", r -> {
                String ref = r.getString(1), type = r.getString(2);
                Timestamp date = r.getTimestamp(3);
                long m = r.getLong(4);
                Compte src = comptes.get(r.getString(5)), dst = comptes.get(r.getString(6));
                Utilisateur u = users.get(r.getString(7));
                if (type.equals("VIREMENT"))
                    a.chargerOperation(new Virement(ref, date, m, u, src, dst), src, dst);
                else
                    a.chargerOperation(type.equals("DEPOT") ? new Depot(ref, date, m, u, src)
                            : new Retrait(ref, date, m, u, src), src);
            });
        }
        return a;
    }

    public Utilisateur connecter(String id, String mdp) {
        Utilisateur u = users.get(id);
        if (u == null || !u.verifierMotDePasse(mdp))
            throw new IllegalArgumentException("Identifiant ou mot de passe incorrect.");
        return u;
    }

    public void ajouterClient(Client cl) throws SQLException, IOException {
        try (Connection c = Connexion.ouvrir()) {
            executer(c, "INSERT INTO client VALUES (?,?,?,?,?,?,?)", cl.getNumero(), cl.getNom(),
                    cl.getPrenom(), cl.getTelephone(), cl.getAdresse(),
                    cl.getTypePiece().name(), cl.getNumeroPiece());
        }
    }
    public void modifierClient(String numero, String tel, String adresse)
        throws SQLException, IOException {
    try (Connection c = Connexion.ouvrir()) {
        executer(c, "UPDATE client SET telephone = ?, adresse = ? WHERE numero = ?",
                tel, adresse, numero);
        }
    }

    public void ajouterCompte(Client cl, Compte co) throws SQLException, IOException {
        try (Connection c = Connexion.ouvrir()) {
            executer(c, "INSERT INTO compte VALUES (?,?,?,?,?)", co.getNumero(), cl.getNumero(),
                    co instanceof CompteEpargne ? "EPARGNE" : "COURANT",
                    new java.sql.Date(co.getDateOuverture().getTime()), co.getSolde());
        }
    }
    public void modifierParametres(Parametres p) throws SQLException, IOException {
    try (Connection c = Connexion.ouvrir()) {
        executer(c, "UPDATE parametres SET decouvert_max = ?, taux_interet = ? WHERE id = 1",
                p.getDecouvertMax(), p.getTauxInteret());
        }
    }

    public void ajouterOperation(Operation o) throws SQLException, IOException {
        Compte src = o instanceof Virement ? ((Virement) o).getSource()
                : o instanceof Depot ? ((Depot) o).getCompte() : ((Retrait) o).getCompte();
        Compte dst = o instanceof Virement ? ((Virement) o).getDestination() : null;
        try (Connection c = Connexion.ouvrir()) {
            c.setAutoCommit(false);   // tout ou rien
            executer(c, "INSERT INTO operation VALUES (?,?,?,?,?,?,?)", o.getReference(),
                    o.getClass().getSimpleName().toUpperCase(), new Timestamp(o.getDate().getTime()),
                    o.getMontant(), src.getNumero(), dst == null ? null : dst.getNumero(),
                    o.getAuteur().getIdentifiant());
            String maj = "UPDATE compte SET solde = ? WHERE numero = ?";
            executer(c, maj, src.getSolde(), src.getNumero());
            if (dst != null) executer(c, maj, dst.getSolde(), dst.getNumero());
            c.commit();
        }
    }

    private interface Ligne { void lire(ResultSet r) throws SQLException; }

    private void lire(Connection c, String table, Ligne ligne) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM " + table)) {
            while (r.next()) ligne.lire(r);
        }
    }

    private void executer(Connection c, String sql, Object... valeurs) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) p.setObject(i + 1, valeurs[i]);
            p.executeUpdate();
        }
    }
}