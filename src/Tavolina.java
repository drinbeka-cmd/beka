import javax.swing.*;
import java.awt.*;

public class Tavolina extends JPanel {
    private int numriTavolines;
    private boolean eHapur;
    private double cmimiHapjes;
    private Klienti klienti;

    private JLabel lblTitulli, lblKlienti, lblPorosia;
    private JProgressBar barDurimi;
    private JButton btnVeprimi;

    public Tavolina(int numriTavolines, boolean eHapur, double cmimiHapjes, Runnable onVeprimKlikuar) {
        this.numriTavolines = numriTavolines;
        this.eHapur = eHapur;
        this.cmimiHapjes = cmimiHapjes;

        setLayout(new GridLayout(5, 1, 3, 3));
        setBorder(BorderFactory.createLineBorder(new Color(120, 80, 50), 2));

        lblTitulli = new JLabel("TAVOLINA #" + numriTavolines, SwingConstants.CENTER);
        lblTitulli.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblKlienti = new JLabel("", SwingConstants.CENTER);
        lblPorosia = new JLabel("", SwingConstants.CENTER);
        lblPorosia.setFont(new Font("Segoe UI", Font.BOLD, 14));

        barDurimi = new JProgressBar(0, 10);
        barDurimi.setStringPainted(true);

        btnVeprimi = new JButton();
        btnVeprimi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVeprimi.addActionListener(e -> onVeprimKlikuar.run());

        add(lblTitulli);
        add(lblKlienti);
        add(lblPorosia);
        add(barDurimi);
        add(btnVeprimi);

        perditesoPamjen();
    }

    public void ulKlientin(Klienti k) {
        this.klienti = k;
        perditesoPamjen();
    }

    public void liroTavolinen() {
        this.klienti = null;
        perditesoPamjen();
    }

    public void hapTavolinen() {
        this.eHapur = true;
        perditesoPamjen();
    }

    public void perditesoPamjen() {
        if (!eHapur) {
            setBackground(new Color(225, 225, 225));
            lblKlienti.setText("E MBYLLUR");
            lblPorosia.setText("Zgjero restorantin");
            barDurimi.setVisible(false);
            btnVeprimi.setText(String.format("Ndërto Tavolinën (€%.0f)", cmimiHapjes));
            btnVeprimi.setBackground(new Color(255, 215, 120));
            btnVeprimi.setEnabled(true);
        } else if (klienti == null) {
            setBackground(new Color(235, 248, 235));
            lblKlienti.setText("Tavolinë e Lirë");
            lblPorosia.setText("Duke pritur klient...");
            barDurimi.setVisible(false);
            btnVeprimi.setText("E Bosh");
            btnVeprimi.setBackground(Color.LIGHT_GRAY);
            btnVeprimi.setEnabled(false);
        } else {
            setBackground(new Color(255, 250, 235));
            lblKlienti.setText("Klienti: " + klienti.getEmriKlientit());
            lblPorosia.setText("Kërkon: " + klienti.getPorosia());
            lblPorosia.setForeground(new Color(120, 40, 10));

            barDurimi.setVisible(true);
            barDurimi.setMaximum(klienti.getDurimiMaksimal());
            barDurimi.setValue(klienti.getDurimi());
            barDurimi.setString(klienti.getDurimi() + "s");

            if (klienti.getDurimi() <= 3) barDurimi.setForeground(Color.RED);
            else if (klienti.getDurimi() <= 6) barDurimi.setForeground(Color.ORANGE);
            else barDurimi.setForeground(new Color(40, 180, 80));

            btnVeprimi.setText(String.format("Shërbe (+€%.2f)", klienti.getCmimi() - klienti.getKostoja()));
            btnVeprimi.setBackground(new Color(80, 200, 110));
            btnVeprimi.setEnabled(true);
        }
    }

    public boolean eshteEHapur() { return eHapur; }
    public double getCmimiHapjes() { return cmimiHapjes; }
    public Klienti getKlienti() { return klienti; }
}