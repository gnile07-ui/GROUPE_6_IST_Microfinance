package ui;

import dao.DonneesDao;
import java.awt.*;
import javax.swing.*;
import metier.*;

public class FenetreConnexion extends JFrame {
    public FenetreConnexion(DonneesDao dao, Agence agence) {
        super("Faso Finance - Connexion");
        setIconImage(new javax.swing.ImageIcon("logo.png").getImage());
        JTextField id = new JTextField(15);
        JPasswordField mdp = new JPasswordField(15);
        JButton bouton = new JButton("Se connecter");
        bouton.setBackground(Bandeau.OR);

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 10, 10));
        formulaire.add(new JLabel("Identifiant"));
        formulaire.add(id);
        formulaire.add(new JLabel("Mot de passe"));
        formulaire.add(mdp);
        formulaire.add(new JLabel());
        formulaire.add(bouton);

        JPanel centre = new JPanel(new GridBagLayout());   // formulaire centré
        centre.add(formulaire);
        add(new Bandeau(), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);

        bouton.addActionListener(e -> {
            try {
                Utilisateur u = dao.connecter(id.getText().trim(), new String(mdp.getPassword()));
                new FenetrePrincipale(dao, agence, u).setVisible(true);
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        getRootPane().setDefaultButton(bouton);
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}