import javax.swing.*;
import java.awt.*;

public class MenujaFillestare extends JFrame {

    public MenujaFillestare() {
        setTitle("Caffe Tycoon - Menuja Kryesore");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel paneli = new JPanel();
        paneli.setLayout(new BoxLayout(paneli, BoxLayout.Y_AXIS));
        paneli.setBackground(new Color(45, 30, 20)); // Ngjyrë kafeje e errët
        paneli.setBorder(BorderFactory.createEmptyBorder(35, 30, 35, 30));

        JLabel titulli = new JLabel("CAFFE TYCOON");
        titulli.setFont(new Font("Segoe UI", Font.BOLD, 38));
        titulli.setForeground(new Color(230, 180, 110));
        titulli.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nenTitulli = new JLabel("Ndërto kafenenë më të suksesshme në qytet!");
        nenTitulli.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        nenTitulli.setForeground(Color.LIGHT_GRAY);
        nenTitulli.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea rregullat = new JTextArea(
                "SI LUHET:\n" +
                "• Shërbeu klientëve kafenë e saktë para se t'u mbarojë durimi.\n" +
                "• Përmirëso ekspresin për të fituar më shumë para për çdo kafe.\n" +
                "• Kujdes! Nëse reputacioni bie në 0%, kafeneja mbyllet!"
        );
        rregullat.setEditable(false);
        rregullat.setBackground(new Color(65, 45, 30));
        rregullat.setForeground(Color.WHITE);
        rregullat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rregullat.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        rregullat.setMaximumSize(new Dimension(420, 120));

        JButton btnStart = new JButton("START GAME");
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnStart.setBackground(new Color(40, 170, 80));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);
        btnStart.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnStart.setMaximumSize(new Dimension(220, 50));

        // Kur klikohet START GAME, hapet klasa CaffeTycoon
        btnStart.addActionListener(e -> {
            dispose(); // Mbyll menunë
            new CaffeTycoon().setVisible(true); // Hap lojën
        });

        paneli.add(titulli);
        paneli.add(Box.createRigidArea(new Dimension(0, 8)));
        paneli.add(nenTitulli);
        paneli.add(Box.createRigidArea(new Dimension(0, 25)));
        paneli.add(rregullat);
        paneli.add(Box.createRigidArea(new Dimension(0, 30)));
        paneli.add(btnStart);

        add(paneli);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MenujaFillestare().setVisible(true);
        });
    }
}