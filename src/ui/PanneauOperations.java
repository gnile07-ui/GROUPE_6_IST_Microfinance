package ui;

import dao.DonneesDao;
import java.awt.*;
import java.awt.event.*;
import java.util.Date;
import javax.swing.*;
import metier.*;

public class PanneauOperations extends JPanel {
    private final JComboBox<String> type =
            new JComboBox<>(new String[]{"Dépôt", "Retrait", "Virement"});
    private final JComboBox<String> source = new JComboBox<>(), destination = new JComboBox<>();
    private final JTextField montant = new JTextField(15);
    private final DonneesDao dao;
    private final Agence agence;
    private final Utilisateur utilisateur;

    public PanneauOperations(DonneesDao dao, Agence agence, Utilisateur utilisateur) {
        this.dao = dao;
        this.agence = agence;
        this.utilisateur = utilisateur;

        JButton valider = new JButton("Valider");
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Opération"));
        form.add(type);
        form.add(new JLabel("Compte"));
        form.add(source);
        form.add(new JLabel("Compte destination"));
        form.add(destination);
        form.add(new JLabel("Montant (FCFA)"));
        form.add(montant);
        form.add(new JLabel());
        form.add(valider);
        add(form);

        destination.setEnabled(false);
        type.addActionListener(e -> destination.setEnabled(type.getSelectedIndex() == 2));
        valider.addActionListener(e -> valider());
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {   // prend en compte les nouveaux comptes
        source.removeAllItems();
        destination.removeAllItems();
        for (Compte c : agence.getComptes()) {
            source.addItem(c.getNumero());
            destination.addItem(c.getNumero());
        }
    }

    private void valider() {
        try {
            if (source.getSelectedItem() == null)
                throw new IllegalArgumentException("Ouvrez d'abord un compte.");
            long somme = Long.parseLong(montant.getText().trim());
            Compte compte = agence.rechercherCompte((String) source.getSelectedItem());
            String reference = "OP-" + System.currentTimeMillis();

            Operation operation;
            if (type.getSelectedIndex() == 0) {
                operation = new Depot(reference, new Date(), somme, utilisateur, compte);
            } else if (type.getSelectedIndex() == 1) {
                operation = new Retrait(reference, new Date(), somme, utilisateur, compte);
            } else {
                Compte dest = agence.rechercherCompte((String) destination.getSelectedItem());
                operation = new Virement(reference, new Date(), somme, utilisateur, compte, dest);
            }

            agence.enregistrerOperation(operation);   // applique les règles
            dao.ajouterOperation(operation);          // sauvegarde dans MySQL
            montant.setText("");
            JOptionPane.showMessageDialog(this,
                    "Opération réussie. Nouveau solde : " + compte.getSolde() + " FCFA");
        } catch (NumberFormatException ex) {
            erreur("Le montant doit être un nombre entier.");
        } catch (Exception ex) {
            erreur(ex.getMessage());
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
