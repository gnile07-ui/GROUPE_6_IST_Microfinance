package ui;

import dao.DonneesDao;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import metier.*;

public class PanneauParametres extends JPanel {
    public PanneauParametres(DonneesDao dao, Agence agence, Utilisateur u) {
        Parametres p = agence.getParametres();
        JTextField decouvert = new JTextField(String.valueOf(p.getDecouvertMax()), 10);
        JTextField taux = new JTextField(
                String.valueOf(Math.round(p.getTauxInteret() * 10000) / 100.0), 10);
        JButton enregistrer = new JButton("Enregistrer");
        JButton interets = new JButton("Appliquer les intérêts annuels");

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Découvert maximal (FCFA)"));
        form.add(decouvert);
        form.add(new JLabel("Taux d'intérêt (%)"));
        form.add(taux);
        form.add(enregistrer);
        form.add(interets);
        add(form);

        enregistrer.addActionListener(e -> {
            try {
                long d = Long.parseLong(decouvert.getText().trim());
                double t = Double.parseDouble(taux.getText().trim().replace(',', '.'));
                if (d < 0 || t < 0)
                    throw new IllegalArgumentException("Les valeurs doivent être positives.");
                p.modifierDecouvert(d);
                p.modifierTaux(t / 100);
                dao.modifierParametres(p);
                message("Paramètres enregistrés.");
            } catch (NumberFormatException ex) {
                message("Saisissez des nombres valides.");
            } catch (Exception ex) {
                message(ex.getMessage());
            }
        });

        interets.addActionListener(e -> {
            try {
                int annee = Calendar.getInstance().get(Calendar.YEAR);
                for (Operation o : agence.getOperations()) {
                    Calendar c = Calendar.getInstance();
                    c.setTime(o.getDate());
                    if (o.getReference().startsWith("INT-") && c.get(Calendar.YEAR) == annee)
                        throw new IllegalStateException("Intérêts déjà appliqués cette année.");
                }
                int avant = agence.getOperations().size();
                agence.appliquerInterets(u);
                java.util.List<Operation> ops = agence.getOperations();
                for (Operation o : ops.subList(avant, ops.size())) dao.ajouterOperation(o);
                message((ops.size() - avant) + " compte(s) crédité(s).");
            } catch (Exception ex) {
                message(ex.getMessage());
            }
        });
    }

    private void message(String texte) {
        JOptionPane.showMessageDialog(this, texte);
    }
} 
