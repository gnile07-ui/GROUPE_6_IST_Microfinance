package ui;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

public class PanneauStatistiques extends JPanel {
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Jour", "Dépôts (FCFA)", "Retraits (FCFA)"}, 0);
    private final JLabel encours = new JLabel();
    private final Agence agence;

    public PanneauStatistiques(Agence agence) {
        super(new BorderLayout(10, 10));
        this.agence = agence;
        JTable table = new JTable(modele);
        table.setDefaultEditor(Object.class, null);
        add(encours, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Map<String, Date> jours = new TreeMap<>(Collections.reverseOrder());
        for (Operation o : agence.getOperations())
            jours.put(format.format(o.getDate()), o.getDate());
        modele.setRowCount(0);
        jours.forEach((jour, date) -> modele.addRow(new Object[]{
                jour, agence.totalDepots(date), agence.totalRetraits(date)}));
        encours.setText("Encours global : " + agence.totalGlobal() + " FCFA");
    }
}