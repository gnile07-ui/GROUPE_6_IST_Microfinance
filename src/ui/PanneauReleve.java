package ui;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

public class PanneauReleve extends JPanel {
    private final JComboBox<String> comptes = new JComboBox<>();
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
    private final JTextField debut = new JTextField("01/01/2026", 8);
    private final JTextField fin = new JTextField(format.format(new Date()), 8);
    private final JLabel solde = new JLabel("Solde : -");
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Date", "Référence", "Type", "Montant (FCFA)"}, 0) {
        public boolean isCellEditable(int l, int c) { return false; }
    };
    private final Agence agence;

    public PanneauReleve(Agence agence) {
        super(new BorderLayout(10, 10));
        this.agence = agence;
        format.setLenient(false);   // refuse une date comme 31/02

        JButton afficher = new JButton("Afficher le relevé");
        JPanel form = new JPanel();
        form.add(new JLabel("Compte"));
        form.add(comptes);
        form.add(new JLabel("Du"));
        form.add(debut);
        form.add(new JLabel("au"));
        form.add(fin);
        form.add(afficher);
        form.add(solde);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);

        afficher.addActionListener(e -> afficher());
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {
        comptes.removeAllItems();
        for (Compte c : agence.getComptes()) comptes.addItem(c.getNumero());
        modele.setRowCount(0);
        solde.setText("Solde : -");
    }

    private void afficher() {
        try {
            if (comptes.getSelectedItem() == null)
                throw new IllegalArgumentException("Aucun compte à afficher.");
            Date du = format.parse(debut.getText().trim());
            Date au = new Date(format.parse(fin.getText().trim()).getTime() + 86_399_999);
            if (du.after(au))
                throw new IllegalArgumentException("La date de début dépasse la date de fin.");

            Compte compte = agence.rechercherCompte((String) comptes.getSelectedItem());
            solde.setText("Solde : " + compte.getSolde() + " FCFA");
            modele.setRowCount(0);
            for (Operation o : compte.getOperations(du, au)) {
                boolean sortie = o instanceof Retrait
                        || (o instanceof Virement && ((Virement) o).getSource() == compte);
                modele.addRow(new Object[]{format.format(o.getDate()), o.getReference(),
                        o.getClass().getSimpleName(), (sortie ? "-" : "+") + o.getMontant()});
            }
        } catch (java.text.ParseException ex) {
            erreur("Date invalide. Format attendu : jj/mm/aaaa.");
        } catch (IllegalArgumentException ex) {
            erreur(ex.getMessage());
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
