import javax.swing.*;
import java.awt.*;

public class ZgjedhjaShtepise extends JFrame {

    public ZgjedhjaShtepise() {
        setTitle("Restoranti 3D Tycoon - Zgjidh Shtëpinë Tënde");
        setSize(800, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Paneli i sipërm
        JPanel paneliSiper = new JPanel(new GridLayout(2, 1));
        paneliSiper.setBackground(new Color(30, 25, 35));
        paneliSiper.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titulli = new JLabel("ZGJIDH SHTËPINË KU DO TË NDËRTOSH RESTORANTIN", SwingConstants.CENTER);
        titulli.setFont(new Font("Arial", Font.BOLD, 20));
        titulli.setForeground(new Color(255, 210, 90));

        JLabel nenTitulli = new JLabel("Nis me kuzhinën USA (Falas), rrit shtëpinë dhe zhblloko Italinë, Francën e Japoninë!", SwingConstants.CENTER);
        nenTitulli.setFont(new Font("Arial", Font.PLAIN, 13));
        nenTitulli.setForeground(Color.LIGHT_GRAY);

        paneliSiper.add(titulli);
        paneliSiper.add(nenTitulli);
        add(paneliSiper, BorderLayout.NORTH);

        // 4 Kartat e Shtëpive
        JPanel qendra = new JPanel(new GridLayout(2, 2, 15, 15));
        qendra.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        qendra.setBackground(new Color(45, 40, 50));

        for (int i = 1; i <= 4; i++) {
            final int opsioni = i;
            Shtepia s = new Shtepia(opsioni);

            JPanel karta = new JPanel(new BorderLayout(8, 8));
            karta.setBackground(s.getNgjyraMurit());
            karta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 215, 100), 2),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));

            JLabel lblEmri = new JLabel(s.getEmri());
            lblEmri.setFont(new Font("Arial", Font.BOLD, 16));
            lblEmri.setForeground(Color.WHITE);

            JTextArea txtPershkrimi = new JTextArea(
                    s.getPershkrimi() + "\n" +
                    "• Tavolina fillestare: " + s.getTavolinatFillestare() + "\n" +
                    "• Bonus fitimi: +€" + String.format("%.2f", s.getBonusiFitimit())
            );
            txtPershkrimi.setEditable(false);
            txtPershkrimi.setLineWrap(true);
            txtPershkrimi.setWrapStyleWord(true);
            txtPershkrimi.setOpaque(false);
            txtPershkrimi.setForeground(new Color(235, 235, 235));
            txtPershkrimi.setFont(new Font("Arial", Font.PLAIN, 13));

            JButton btnZgjidh = new JButton("Zgjidh këtë Shtëpi & Fillo");
            btnZgjidh.setFont(new Font("Arial", Font.BOLD, 13));
            btnZgjidh.setBackground(new Color(50, 180, 90));
            btnZgjidh.setForeground(Color.WHITE);
            btnZgjidh.setFocusPainted(false);

            btnZgjidh.addActionListener(e -> {
                dispose();
                JFrame dritarjaLojes = new JFrame("Restoranti 3D - " + s.getEmri());
                dritarjaLojes.add(new LojaRestoranti3D(s));
                dritarjaLojes.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                dritarjaLojes.setResizable(false);
                dritarjaLojes.pack();
                dritarjaLojes.setLocationRelativeTo(null);
                dritarjaLojes.setVisible(true);
            });

            karta.add(lblEmri, BorderLayout.NORTH);
            karta.add(txtPershkrimi, BorderLayout.CENTER);
            karta.add(btnZgjidh, BorderLayout.SOUTH);

            qendra.add(karta);
        }

        add(qendra, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ZgjedhjaShtepise().setVisible(true);
        });
    }
}

