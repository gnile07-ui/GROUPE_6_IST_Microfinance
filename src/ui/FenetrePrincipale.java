package ui;

import dao.DonneesDao;
import javax.swing.*;
import metier.*;

public class FenetrePrincipale extends JFrame {
    public FenetrePrincipale(DonneesDao dao, Agence agence, Utilisateur u) {
        super("Faso Finance - " + u.getNom());
        setIconImage(new javax.swing.ImageIcon("logo.png").getImage());
        JTabbedPane onglets = new JTabbedPane(); 
        if (u instanceof AgentGuichetier) {
            onglets.addTab("Clients", new PanneauClients(dao, agence));
            onglets.addTab("Comptes", new PanneauComptes(dao, agence));
            onglets.addTab("Opérations", new PanneauOperations(dao, agence, u));
        } else {
            onglets.addTab("Comptes à découvert", new PanneauDecouverts(agence));
            onglets.addTab("Statistiques", new PanneauStatistiques(agence));
            onglets.addTab("Paramètres", new PanneauParametres(dao, agence, u));
        }
        onglets.addTab("Solde et relevé", new PanneauReleve(agence));

        add(onglets);
        add(new Bandeau(), java.awt.BorderLayout.NORTH);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
