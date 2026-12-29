package ui;

import dao.DonneesDao;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

public class PanneauComptes extends JPanel {
    private final JComboBox<String> clients = new JComboBox<>();
    private final JComboBox<TypeCompte> type = new JComboBox<>(TypeCompte.values());
    private final JTextField recherche = new JTextField(15);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Numéro", "Type", "Client", "Solde (FCFA)"}, 0) {
        public boolean isCellEditable(int l, int c) { return false; }
    };
    private final DonneesDao dao;
    private final Agence agence;

    public PanneauComptes(DonneesDao dao, Agence agence) {
        super(new BorderLayout(10, 10));
        this.dao = dao;
        this.agence = agence;

        JButton ouvrir = new JButton("Ouvrir le compte");
        JButton chercher = new JButton("Rechercher");
        JPanel form = new JPanel();
        form.add(new JLabel("Client"));
        form.add(clients);
        form.add(new JLabel("Type"));
        form.add(type);
        form.add(ouvrir);
        form.add(Box.createHorizontalStrut(30));
        form.add(recherche);
        form.add(chercher);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);

        ouvrir.addActionListener(e -> ouvrir());
        chercher.addActionListener(e -> afficherComptes());
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {   // prend en compte les nouveaux clients
        clients.removeAllItems();
        for (Client c : agence.getClients())
            clients.addItem(c.getNumero() + " - " + c.getNom() + " " + c.getPrenom());
        afficherComptes();
    }

    private Client trouverClient(String numero) {
        for (Client c : agence.getClients())
            if (c.getNumero().equals(numero)) return c;
        throw new IllegalArgumentException("Sélectionnez un client.");
    }

    private void ouvrir() {
        try {
            String choix = (String) clients.getSelectedItem();
            if (choix == null) throw new IllegalArgumentException("Ajoutez d'abord un client.");
            Client client = trouverClient(choix.split(" - ")[0]);
            Compte compte = agence.ouvrirCompte(client, (TypeCompte) type.getSelectedItem());
            dao.ajouterCompte(client, compte);
            afficherComptes();
            JOptionPane.showMessageDialog(this, "Compte ouvert : " + compte.getNumero());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherComptes() {
        String mot = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Compte co : agence.getComptes()) {
            Client c = trouverClient(co.getNumero().substring(3));
            String nom = c.getNom() + " " + c.getPrenom();
            if ((co.getNumero() + " " + nom).toLowerCase().contains(mot))
                modele.addRow(new Object[]{co.getNumero(),
                        co instanceof CompteEpargne ? "Épargne" : "Courant",
                        nom, co.getSolde()});
        }
    }
}
