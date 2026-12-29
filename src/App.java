import dao.DonneesDao;
import javax.swing.JOptionPane;
import metier.Agence;
import ui.FenetreConnexion;

public class App {
    public static void main(String[] args) {
        try {
            DonneesDao dao = new DonneesDao();
            Agence agence = dao.charger();
            new FenetreConnexion(dao, agence).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Base inaccessible : " + e.getMessage());
        }
    }
}