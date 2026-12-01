import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CaffeTycoon extends JFrame {
    // Statistikat e Shefit
    private double parate = 30.00;
    private int reputacioni = 100;
    private int klientetESherbyer = 0;

    // Klasat e lidhura
    private MenujaBotes menujaBotes;
    private Stafi stafi;
    private List<Tavolina> tavolinat;
    private Random random = new Random();

    // GUI
    private JLabel lblParate, lblReputacioni, lblStatistika, lblMesazhi;
    private JButton btnKamerier, btnKuzhinier;
    private JButton btnItali, btnFrance, btnMeksike, btnJaponi;
    private Timer timerLojes;

    public CaffeTycoon() {
        menujaBotes = new MenujaBotes();
        stafi = new Stafi();
        tavolinat = new ArrayList<>();

        setTitle("Restaurant & Caffe Tycoon - Shefi i Restorantit");
        setSize(920, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // 1. PANELI I SIPËRM (Statusi i Restorantit)
        JPanel paneliSiper = new JPanel(new GridLayout(1, 3));
        paneliSiper.setBackground(new Color(40, 25, 18));
        paneliSiper.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        lblParate = new JLabel("Buxheti: €30.00");
        lblParate.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblParate.setForeground(new Color(100, 240, 100));

        lblReputacioni = new JLabel("Reputacioni: 100%", SwingConstants.CENTER);
        lblReputacioni.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblReputacioni.setForeground(Color.YELLOW);

        lblStatistika = new JLabel("Klientë të shërbyer: 0", SwingConstants.RIGHT);
        lblStatistika.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblStatistika.setForeground(Color.WHITE);

        paneliSiper.add(lblParate);
        paneliSiper.add(lblReputacioni);
        paneliSiper.add(lblStatistika);
        add(paneliSiper, BorderLayout.NORTH);

        // 2. SALLA E RESTORANTIT (4 Tavolina në qendër)
        JPanel sallaRestorantit = new JPanel(new GridLayout(2, 2, 12, 12));
        sallaRestorantit.setBorder(BorderFactory.createTitledBorder("Salla e Restorantit (Kliko 'Shërbe' ose 'Ndërto')"));

        // Krijojmë 4 tavolina (vetëm e para është e hapur në fillim)
        double[] cmimetTavolinave = {0, 35.0, 70.0, 120.0};
        for (int i = 0; i < 4; i++) {
            final int indeksi = i;
            Tavolina t = new Tavolina(i + 1, i == 0, cmimetTavolinave[i], () -> klikoTavolinen(indeksi));
            tavolinat.add(t);
            sallaRestorantit.add(t);
        }
        add(sallaRestorantit, BorderLayout.CENTER);

        // 3. ZYRA E SHEFIT (Punëtorët dhe Kuzhinat e Botës)
        JPanel zyraShefit = new JPanel(new GridLayout(7, 1, 6, 6));
        zyraShefit.setPreferredSize(new Dimension(280, 0));
        zyraShefit.setBorder(BorderFactory.createTitledBorder("Zyra e Shefit (Stafi & Menyja)"));

        btnKamerier = new JButton("Punëso Kamerier (€50) [0/3]");
        btnKamerier.setBackground(new Color(180, 220, 255));
        btnKamerier.addActionListener(e -> punesoKamerier());

        btnKuzhinier = new JButton("Punëso Kuzhinier (€75) [0/3]");
        btnKuzhinier.setBackground(new Color(255, 200, 180));
        btnKuzhinier.addActionListener(e -> punesoKuzhinier());

        JLabel lblNdare = new JLabel("--- Zhblloko Kuzhinat ---", SwingConstants.CENTER);
        lblNdare.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnItali = new JButton("Itali: Tiramisu (€40)");
        btnFrance = new JButton("Francë: Croissant (€80)");
        btnMeksike = new JButton("Meksikë: Tacos (€140)");
        btnJaponi = new JButton("Japoni: Sushi (€220)");

        btnItali.addActionListener(e -> blejKuzhine("Italiane", MenujaBotes.CMIMI_ITALIANE, btnItali));
        btnFrance.addActionListener(e -> blejKuzhine("Franceze", MenujaBotes.CMIMI_FRANCEZE, btnFrance));
        btnMeksike.addActionListener(e -> blejKuzhine("Meksikane", MenujaBotes.CMIMI_MEKSIKANE, btnMeksike));
        btnJaponi.addActionListener(e -> blejKuzhine("Japoneze", MenujaBotes.CMIMI_JAPONEZE, btnJaponi));

        zyraShefit.add(btnKamerier);
        zyraShefit.add(btnKuzhinier);
        zyraShefit.add(lblNdare);
        zyraShefit.add(btnItali);
        zyraShefit.add(btnFrance);
        zyraShefit.add(btnMeksike);
        zyraShefit.add(btnJaponi);
        add(zyraShefit, BorderLayout.EAST);

        // 4. PANELI I POSHTËM (Njoftimet e Shefit)
        lblMesazhi = new JLabel("Mirësevjen Shef! Shërbe klientët, ndërto tavolina të reja dhe punëso staf!", SwingConstants.CENTER);
        lblMesazhi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMesazhi.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        add(lblMesazhi, BorderLayout.SOUTH);

        // Vendosim klientin e parë dhe nisim orën e restorantit
        tavolinat.get(0).ulKlientin(new Klienti(1, menujaBotes));
        nisLojen();
    }

    private void nisLojen() {
        timerLojes = new Timer(1000, e -> {
            // 1. Përditëso çdo tavolinë
            for (Tavolina t : tavolinat) {
                if (!t.eshteEHapur()) continue;

                if (t.getKlienti() != null) {
                    // Kontrollo nëse kamerieri e shërben automatikisht
                    if (stafi.getNumriKameriereve() > 0 && random.nextInt(100) < stafi.merrShansinESherbimitAutomatik()) {
                        sherbeKlientinNeTavoline(t, true);
                        continue;
                    }

                    // Ul durimin e klientit
                    t.getKlienti().ulDurimin();
                    t.perditesoPamjen();

                    if (t.getKlienti().kaIkur()) {
                        reputacioni -= 15;
                        lblMesazhi.setText("Klienti " + t.getKlienti().getEmriKlientit() + " iku i mërzitur! (-15% Reputacion)");
                        t.liroTavolinen();
                        perditesoEkranin();

                        if (reputacioni <= 0) {
                            mbaroLojen();
                            return;
                        }
                    }
                } else {
                    // 45% shans çdo sekondë që të vijë një klient i ri te tavolina e lirë
                    if (random.nextInt(100) < 45) {
                        int niveli = 1 + (klientetESherbyer / 10);
                        t.ulKlientin(new Klienti(niveli, menujaBotes));
                    }
                }
            }
        });
        timerLojes.start();
    }

    private void klikoTavolinen(int indeksi) {
        Tavolina t = tavolinat.get(indeksi);

        if (!t.eshteEHapur()) {
            // Blen dhe ndërton tavolinën e re
            if (parate >= t.getCmimiHapjes()) {
                parate -= t.getCmimiHapjes();
                t.hapTavolinen();
                lblMesazhi.setText("Ndërtove Tavolinën #" + (indeksi + 1) + "! Tani mund të presësh më shumë klientë!");
                perditesoEkranin();
            } else {
                lblMesazhi.setText("Nuk ke mjaftueshëm para për të ndërtuar këtë tavolinë!");
            }
        } else if (t.getKlienti() != null) {
            // Shefi shërben vetë klientin
            sherbeKlientinNeTavoline(t, false);
        }
    }

    private void sherbeKlientinNeTavoline(Tavolina t, boolean ngaKamerieri) {
        Klienti k = t.getKlienti();
        if (k == null) return;

        double fitimiBaze = k.getCmimi() - k.getKostoja();
        double bonusiKuzhinierit = stafi.merrBonusinEKuzhinierit();
        double fitimiTotal = fitimiBaze + bonusiKuzhinierit;

        parate += fitimiTotal;
        klientetESherbyer++;
        reputacioni = Math.min(100, reputacioni + 2);

        String kushSherbeu = ngaKamerieri ? "Kamerieri shërbeu" : "Ti shërbeve";
        lblMesazhi.setText(String.format("%s %s për %s (+€%.2f)", kushSherbeu, k.getPorosia(), k.getEmriKlientit(), fitimiTotal));

        t.liroTavolinen();
        perditesoEkranin();
    }

    private void punesoKamerier() {
        if (parate >= Stafi.CMIMI_KAMERIERIT) {
            if (stafi.punesoKamerier()) {
                parate -= Stafi.CMIMI_KAMERIERIT;
                int nr = stafi.getNumriKameriereve();
                btnKamerier.setText("Punëso Kamerier (€50) [" + nr + "/3]");
                if (nr == Stafi.MAX_STAF) btnKamerier.setEnabled(false);
                lblMesazhi.setText("Punësove një Kamerier! Tani ata shërbejnë tavolinat automatikisht!");
                perditesoEkranin();
            }
        } else {
            lblMesazhi.setText("Duhen €50 për të punësuar një Kamerier!");
        }
    }

    private void punesoKuzhinier() {
        if (parate >= Stafi.CMIMI_KUZHINIERIT) {
            if (stafi.punesoKuzhinier()) {
                parate -= Stafi.CMIMI_KUZHINIERIT;
                int nr = stafi.getNumriKuzhinierve();
                btnKuzhinier.setText("Punëso Kuzhinier (€75) [" + nr + "/3]");
                if (nr == Stafi.MAX_STAF) btnKuzhinier.setEnabled(false);
                lblMesazhi.setText("Punësove një Kuzhinier! Çdo pjatë tani sjell +€1.25 bonus!");
                perditesoEkranin();
            }
        } else {
            lblMesazhi.setText("Duhen €75 për të punësuar një Kuzhinier!");
        }
    }

    private void blejKuzhine(String emri, double cmimi, JButton butoni) {
        if (parate >= cmimi) {
            if (menujaBotes.blijeKuzhinen(emri)) {
                parate -= cmimi;
                butoni.setText(emri + " (E HAPUR)");
                butoni.setEnabled(false);
                butoni.setBackground(new Color(180, 240, 180));
                lblMesazhi.setText("Zhbllokove kuzhinën " + emri + "! Klientët tani do ta porosisin!");
                perditesoEkranin();
            }
        } else {
            lblMesazhi.setText("Nuk ke mjaftueshëm buxhet! Duhen €" + String.format("%.0f", cmimi));
        }
    }

    private void perditesoEkranin() {
        lblParate.setText(String.format("Buxheti: €%.2f", parate));
        lblReputacioni.setText("Reputacioni: " + Math.max(0, reputacioni) + "%");
        lblStatistika.setText("Klientë të shërbyer: " + klientetESherbyer);
    }

    private void mbaroLojen() {
        timerLojes.stop();
        int zgjedhja = JOptionPane.showConfirmDialog(
                this,
                "RESTORANTI U MBYLL! Reputacioni ra në 0%.\n" +
                "Klientë të shërbyer gjithsej: " + klientetESherbyer + "\n\n" +
                "A dëshiron të fillosh një restorant të ri?",
                "Game Over",
                JOptionPane.YES_NO_OPTION
        );

        dispose();
        if (zgjedhja == JOptionPane.YES_OPTION) {
            new CaffeTycoon().setVisible(true);
        } else {
            new MenujaFillestare().setVisible(true);
        }
    }
}