package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

public class PanneauDecouverts extends JPanel {
    private final DefaultTableModel modele =
            new DefaultTableModel(new String[]{"Compte", "Solde (FCFA)"}, 0);
    private final Agence agence;

    public PanneauDecouverts(Agence agence) {
        super(new BorderLayout());
        this.agence = agence;
        JTable table = new JTable(modele);
        table.setDefaultEditor(Object.class, null);   // lecture seule
        add(new JScrollPane(table));
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {
        modele.setRowCount(0);
        for (CompteCourant c : agence.listerComptesADecouvert())
            modele.addRow(new Object[]{c.getNumero(), c.getSolde()});
    }
}
