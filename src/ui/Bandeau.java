package ui;

import java.awt.*;
import java.io.File;
import javax.swing.*;

public class Bandeau extends JPanel {
    public static final Color VERT = new Color(0, 105, 75);
    public static final Color OR = new Color(240, 180, 40);

    public Bandeau() {
        super(new FlowLayout(FlowLayout.LEFT, 15, 8));
        setBackground(VERT);

        if (new File("logo.png").exists()) {
            Image image = new ImageIcon("logo.png").getImage()
                    .getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            add(new JLabel(new ImageIcon(image)));
        } else {
            JLabel logo = new JLabel("FF", SwingConstants.CENTER);
            logo.setOpaque(true);
            logo.setBackground(OR);
            logo.setForeground(VERT);
            logo.setFont(new Font("SansSerif", Font.BOLD, 22));
            logo.setPreferredSize(new Dimension(50, 50));
            add(logo);
        }

        JLabel titre = new JLabel("<html><b style='font-size:15px'>Faso Finance</b><br>"
                + "<i>Votre argent, votre avenir&nbsp;&nbsp;</i></html>");
        titre.setForeground(Color.WHITE);
        add(titre);
    }
}