package ui;

import dao.DonneesDao;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

public class PanneauClients extends JPanel {
        private final JTextField nom = new JTextField(15), prenom = new JTextField(15),
            tel = new JTextField(15), adresse = new JTextField(15),
            piece = new JTextField(15), recherche = new JTextField(20);
    private final JComboBox<TypePiece> type = new JComboBox<>(TypePiece.values());
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Numéro", "Nom", "Prénom", "Téléphone", "Adresse"}, 0) {
        public boolean isCellEditable(int l, int c) { return false; }
    };
    private final JTable table = new JTable(modele);
    private final DonneesDao dao;
    private final Agence agence;

    public PanneauClients(DonneesDao dao, Agence agence) {
        super(new BorderLayout(10, 10));
        this.dao = dao;
        this.agence = agence;

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        champ(form, "Nom *", nom);
        champ(form, "Prénom *", prenom);
        champ(form, "Téléphone *", tel);
        champ(form, "Adresse", adresse);
        champ(form, "Type de pièce", type);
        champ(form, "N° de pièce *", piece);
        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier la sélection");
        form.add(ajouter);
        form.add(modifier);

        JButton chercher = new JButton("Rechercher");
        JPanel barre = new JPanel();
        barre.add(recherche);
        barre.add(chercher);

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.CENTER));
        gauche.add(form);
        haut.add(gauche, BorderLayout.CENTER);
        haut.add(barre, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ajouter.addActionListener(e -> ajouter());
        modifier.addActionListener(e -> modifier());
        chercher.addActionListener(e -> rafraichir());
        rafraichir();
    }

    private void champ(JPanel form, String texte, JComponent saisie) {
        form.add(new JLabel(texte));
        form.add(saisie);
    }

    private void ajouter() {
        try {
            if (nom.getText().isBlank() || prenom.getText().isBlank() || piece.getText().isBlank())
                throw new IllegalArgumentException("Remplissez les champs marqués *.");
            verifierTelephone();
            Client c = new Client(String.format("CL%03d", agence.getClients().size() + 1),
                    nom.getText().trim(), prenom.getText().trim(), tel.getText().trim(),
                    adresse.getText().trim(), (TypePiece) type.getSelectedItem(),
                    piece.getText().trim());
            dao.ajouterClient(c);
            agence.ajouterClient(c);
            rafraichir();
            JOptionPane.showMessageDialog(this, "Client ajouté : " + c.getNumero());
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void modifier() {
        try {
            int ligne = table.getSelectedRow();
            if (ligne < 0) throw new IllegalArgumentException("Sélectionnez un client.");
            verifierTelephone();
            for (Client c : agence.getClients()) {
                if (c.getNumero().equals(modele.getValueAt(ligne, 0))) {
                    dao.modifierClient(c.getNumero(), tel.getText().trim(), adresse.getText().trim());
                    c.modifierCoordonnees(tel.getText().trim(), adresse.getText().trim());
                }
            }
            rafraichir();
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void verifierTelephone() {
        if (!tel.getText().trim().matches("\\d{8}"))
            throw new IllegalArgumentException("Le téléphone doit contenir 8 chiffres.");
    }

    private void erreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void rafraichir() {
        String mot = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Client c : agence.getClients()) {
            String texte = c.getNumero() + " " + c.getNom() + " " + c.getPrenom();
            if (texte.toLowerCase().contains(mot))
                modele.addRow(new Object[]{c.getNumero(), c.getNom(), c.getPrenom(),
                        c.getTelephone(), c.getAdresse()});
        }
    }
}
