import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Restoranti3D extends JPanel implements ActionListener {

    // Përmasat e dritares
    public static final int GJERESIA = 950;
    public static final int LARTESIA = 680;

    // Ekonomiku i Restorantit
    private double buxheti = 35.00;
    private int reputacioni = 100;
    private int klientetESherbyer = 0;
    private int niveliKuzhines = 1; // 1=Kafe, 2=+Itali, 3=+Francë, 4=+Meksikë, 5=+Japoni

    // Stafi i punësuar
    private boolean kaKuzhinier = false;
    private boolean kaKamerier = false;
    private double kamerieriX = 350, kamerieriY = 220;

    // Personazhi i Lojtarit (Shefi)
    private double shefiX = 450, shefiY = 260;
    private double shpejtesiaShefit = 4.2;
    private String pjataNeDore = null; // Çfarë mban shefi në dorë tani

    // Objektet 3D në restorant
    private List<Tavolina3D> tavolinat;
    private List<Teksti3D> efektetTekstit;
    private Random random = new Random();
    private Timer timer;

    // Kontrollet e tastierës
    private boolean lart, poshte, majtas, djathtas;
    private String mesazhiAktiv = "Ec te Banaku (kafeja) -> merr porosinë [SPACE] -> dërgoje te tavolina!";

    public Restoranti3D() {
        setPreferredSize(new Dimension(GJERESIA, LARTESIA));
        setBackground(new Color(28, 24, 32));
        setFocusable(true);
        addKeyListener(new Kontrolluesi());

        inicializoTavolinat();

        timer = new Timer(16, this); // 60 FPS
        timer.start();
    }

    private void inicializoTavolinat() {
        tavolinat = new ArrayList<>();
        efektetTekstit = new ArrayList<>();

        // 4 Tavolina të vendosura në sallën 3D (x, y, eHapur, cmimiNdertimit)
        tavolinat.add(new Tavolina3D(1, 250, 330, true, 0));
        tavolinat.add(new Tavolina3D(2, 650, 330, false, 40));
        tavolinat.add(new Tavolina3D(3, 250, 500, false, 80));
        tavolinat.add(new Tavolina3D(4, 650, 500, false, 130));

        // Klienti i parë ulet menjëherë te Tavolina 1
        tavolinat.get(0).ulKlientTeRi(niveliKuzhines);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (reputacioni <= 0) return;

        perditesoShefin();
        perditesoKamerierin();
        perditesoTavolinat();
        perditesoTekstet();
        repaint();
    }

    private void perditesoShefin() {
        if (lart) shefiY -= shpejtesiaShefit;
        if (poshte) shefiY += shpejtesiaShefit;
        if (majtas) shefiX -= shpejtesiaShefit;
        if (djathtas) shefiX += shpejtesiaShefit;

        // Kufijtë e sallës 3D
        shefiX = Math.max(130, Math.min(GJERESIA - 130, shefiX));
        shefiY = Math.max(210, Math.min(LARTESIA - 90, shefiY));
    }

    private void perditesoKamerierin() {
        if (!kaKamerier) return;

        // Gjej një tavolinë që ka klient
        Tavolina3D synimi = null;
        for (Tavolina3D t : tavolinat) {
            if (t.eHapur && t.kaKlient) {
                synimi = t;
                break;
            }
        }

        if (synimi != null) {
            double dx = synimi.x - kamerieriX;
            double dy = (synimi.y - 45) - kamerieriY;
            double distanca = Math.hypot(dx, dy);

            if (distanca > 15) {
                kamerieriX += (dx / distanca) * 2.2;
                kamerieriY += (dy / distanca) * 2.2;
            } else {
                // Kamerieri shërben klientin automatikisht
                sherbeTavolinen(synimi, true);
            }
        }
    }

    private void perditesoTavolinat() {
        for (Tavolina3D t : tavolinat) {
            if (!t.eHapur) continue;

            if (t.kaKlient) {
                t.durimi -= 0.016; // Zbret 1 në sekondë (60 FPS)
                if (t.durimi <= 0) {
                    reputacioni -= 15;
                    t.kaKlient = false;
                    shtoTekst("-15% Reputacion!", t.x, t.y - 40, Color.RED);
                    mesazhiAktiv = "Klienti te Tavolina #" + t.id + " u mërzit dhe iku!";
                }
            } else {
                // Shans që të vijë klient i ri
                if (random.nextInt(180) == 0) {
                    t.ulKlientTeRi(niveliKuzhines);
                }
            }
        }
    }

    private void perditesoTekstet() {
        efektetTekstit.removeIf(t -> {
            t.y -= 0.8;
            t.jeta--;
            return t.jeta <= 0;
        });
    }

    // Veprimi kur shtyp SPACE ose E
    private void ndervepro() {
        // 1. Kontrollo nëse je afër Banakut të Kuzhinës (lart në mes: x=475, y=210)
        if (Math.hypot(shefiX - 475, shefiY - 210) < 110) {
            // Gjej çfarë porosie kërkon klienti më urgjent
            Tavolina3D tavolinaUrgjente = null;
            for (Tavolina3D t : tavolinat) {
                if (t.eHapur && t.kaKlient) {
                    if (tavolinaUrgjente == null || t.durimi < tavolinaUrgjente.durimi) {
                        tavolinaUrgjente = t;
                    }
                }
            }

            if (tavolinaUrgjente != null) {
                pjataNeDore = tavolinaUrgjente.porosia;
                mesazhiAktiv = "Morë " + pjataNeDore + "! Tani dërgoje te Tavolina #" + tavolinaUrgjente.id + "!";
                shtoTekst("Morë: " + pjataNeDore, shefiX, shefiY - 50, Color.CYAN);
            } else {
                mesazhiAktiv = "Nuk ka asnjë klient që pret porosi tani!";
            }
            return;
        }

        // 2. Kontrollo nëse je afër ndonjë Tavoline 3D
        for (Tavolina3D t : tavolinat) {
            if (Math.hypot(shefiX - t.x, shefiY - t.y) < 95) {
                if (!t.eHapur) {
                    // Ndërto tavolinën e re
                    if (buxheti >= t.cmimiNdertimit) {
                        buxheti -= t.cmimiNdertimit;
                        t.eHapur = true;
                        mesazhiAktiv = "Urime! Ndërtove Tavolinën #" + t.id + " në 3D!";
                        shtoTekst("-€" + (int) t.cmimiNdertimit, t.x, t.y - 30, Color.YELLOW);
                    } else {
                        mesazhiAktiv = "Duhen €" + (int) t.cmimiNdertimit + " për të ndërtuar Tavolinën #" + t.id + "!";
                    }
                } else if (t.kaKlient) {
                    if (pjataNeDore != null && pjataNeDore.equals(t.porosia)) {
                        sherbeTavolinen(t, false);
                        pjataNeDore = null;
                    } else if (pjataNeDore == null) {
                        mesazhiAktiv = "Shko te Banaku lart për të marrë " + t.porosia + "!";
                    } else {
                        mesazhiAktiv = "Gabim! Ke " + pjataNeDore + ", por klienti kërkon " + t.porosia + "!";
                    }
                }
                return;
            }
        }
    }

    private void sherbeTavolinen(Tavolina3D t, boolean ngaKamerieri) {
        double bonusiKuzhinierit = kaKuzhinier ? 3.50 : 0.0;
        double fitimi = t.fitimiPorosise + bonusiKuzhinierit;

        buxheti += fitimi;
        klientetESherbyer++;
        reputacioni = Math.min(100, reputacioni + 3);
        t.kaKlient = false;

        String kush = ngaKamerieri ? "Kamerieri shërbeu" : "Ti shërbeve";
        mesazhiAktiv = String.format("%s %s (+€%.2f)!", kush, t.porosia, fitimi);
        shtoTekst(String.format("+€%.2f", fitimi), t.x, t.y - 40, new Color(80, 255, 100));
    }

    private void shtoTekst(String tekst, double x, double y, Color ngjyra) {
        efektetTekstit.add(new Teksti3D(tekst, x, y, ngjyra));
    }

    // ==================== VIZATIMI 3D (RENDERING) ====================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        vizatoSallen3D(g2d);
        vizatoBanakun3D(g2d);

        // Vizato Kuzhinierin nëse është punësuar (prapa banakut)
        if (kaKuzhinier) {
            vizatoPersonazh3D(g2d, 475, 130, new Color(255, 120, 50), true, "Kuzhinieri");
        }

        // Vizato Tavolinat dhe Klientët
        for (Tavolina3D t : tavolinat) {
            vizatoTavolinen3D(g2d, t);
        }

        // Vizato Kamerierin nëse është punësuar
        if (kaKamerier) {
            vizatoPersonazh3D(g2d, kamerieriX, kamerieriY, new Color(50, 160, 255), false, "Kamerieri");
        }

        // Vizato Lojtarin (Shefin)
        vizatoPersonazh3D(g2d, shefiX, shefiY, new Color(60, 210, 110), true, "TI (Shefi)");

        // Vizato pjatën që mban shefi në dorë
        if (pjataNeDore != null) {
            g2d.setColor(Color.WHITE);
            g2d.fillOval((int) shefiX + 12, (int) shefiY - 25, 18, 10);
            g2d.setColor(Color.CYAN);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.drawString(pjataNeDore, (int) shefiX - 20, (int) shefiY - 62);
        }

        // Efektet e teksteve (+€)
        for (Teksti3D txt : efektetTekstit) {
            g2d.setColor(txt.ngjyra);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2d.drawString(txt.teksti, (int) txt.x - 25, (int) txt.y);
        }

        vizatoPanelinControl(g2d);

        if (reputacioni <= 0) {
            vizatoGameOver(g2d);
        }
    }

    private void vizatoSallen3D(Graphics2D g) {
        // Muret me perspektivë 3D
        g.setColor(new Color(65, 50, 40));
        g.fillPolygon(new int[]{80, GJERESIA - 80, GJERESIA - 140, 140}, new int[]{60, 60, 170, 170}, 4);

        // Dyshemeja e restorantit (Trapezoid 3D)
        g.setColor(new Color(145, 110, 80));
        g.fillPolygon(
                new int[]{140, GJERESIA - 140, GJERESIA - 50, 50},
                new int[]{170, 170, LARTESIA - 60, LARTESIA - 60},
                4
        );

        // Vijat e pllakave në 3D për efekt thellësie
        g.setColor(new Color(120, 90, 65));
        for (int i = 1; i < 8; i++) {
            int topX = 140 + i * ((GJERESIA - 280) / 8);
            int botX = 50 + i * ((GJERESIA - 100) / 8);
            g.drawLine(topX, 170, botX, LARTESIA - 60);
        }
        for (int y = 220; y < LARTESIA - 60; y += 55) {
            g.drawLine(90, y, GJERESIA - 90, y);
        }
    }

    private void vizatoBanakun3D(Graphics2D g) {
        int bx = 340, by = 145, bw = 270, bh = 45;

        // Pjesa e përparme e banakut (lartësia 3D)
        g.setColor(new Color(70, 40, 20));
        g.fillRect(bx, by + 15, bw, bh);

        // Sipërfaqja e banakut
        g.setColor(new Color(190, 150, 110));
        g.fillRect(bx - 5, by, bw + 10, 20);

        // Ekspresi i kafesë dhe pajisjet mbi banak
        g.setColor(Color.DARK_GRAY);
        g.fillRect(bx + 30, by - 22, 40, 25);
        g.setColor(Color.RED);
        g.fillOval(bx + 45, by - 15, 8, 8);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.drawString("BANAKU I KUZHINËS [SPACE]", bx + 55, by + 42);
    }

    private void vizatoTavolinen3D(Graphics2D g, Tavolina3D t) {
        int tx = (int) t.x;
        int ty = (int) t.y;

        if (!t.eHapur) {
            // Vizato zonën e ndërtimit (hologram / kuti ndërtimi)
            g.setColor(new Color(255, 215, 0, 70));
            g.fillOval(tx - 45, ty - 25, 90, 50);
            g.setColor(Color.YELLOW);
            g.drawOval(tx - 45, ty - 25, 90, 50);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.drawString("Ndërto (€" + (int) t.cmimiNdertimit + ") [SPACE]", tx - 52, ty + 5);
            return;
        }

        // Vizato Klientin nëse është ulur (prapa tavolinës)
        if (t.kaKlient) {
            vizatoPersonazh3D(g, tx, ty - 25, new Color(220, 80, 120), false, "");
        }

        // Këmba e tavolinës 3D
        g.setColor(new Color(50, 30, 15));
        g.fillRect(tx - 8, ty, 16, 28);

        // Sipërfaqja ovale e tavolinës 3D (me trashësi)
        g.setColor(new Color(100, 60, 30));
        g.fillOval(tx - 45, ty - 15, 90, 42);
        g.setColor(new Color(235, 225, 210)); // Mbulesa e bardhë
        g.fillOval(tx - 43, ty - 18, 86, 38);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.drawString("#" + t.id, tx - 7, ty + 5);

        // Shfaq porosinë dhe shiritin e durimit mbi klientin
        if (t.kaKlient) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRoundRect(tx - 55, ty - 85, 110, 32, 10, 10);

            g.setColor(Color.YELLOW);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.drawString(t.porosia, tx - 48, ty - 68);

            // Shiriti i durimit
            g.setColor(Color.RED);
            g.fillRect(tx - 48, ty - 62, 96, 5);
            g.setColor(Color.GREEN);
            int gjeresia = (int) (96 * (t.durimi / t.durimiMax));
            g.fillRect(tx - 48, ty - 62, Math.max(0, gjeresia), 5);
        }
    }

    private void vizatoPersonazh3D(Graphics2D g, double x, double y, Color ngjyraRrobave, boolean kaKapeleShefi, String etiketa) {
        int px = (int) x;
        int py = (int) y;

        // Hija në dysheme
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(px - 16, py - 5, 32, 14);

        // Trupi 3D (Cilindër)
        g.setColor(ngjyraRrobave);
        g.fillRoundRect(px - 13, py - 32, 26, 32, 12, 12);

        // Koka
        g.setColor(new Color(255, 215, 180));
        g.fillOval(px - 11, py - 48, 22, 22);

        // Kapela e Shefit/Kuzhinierit
        if (kaKapeleShefi) {
            g.setColor(Color.WHITE);
            g.fillRect(px - 9, py - 56, 18, 10);
            g.fillOval(px - 12, py - 63, 24, 12);
        }

        if (!etiketa.isEmpty()) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.drawString(etiketa, px - 22, py + 18);
        }
    }

    private void vizatoPanelinControl(Graphics2D g) {
        // Shiriti i sipërm me statistikat dhe butonat e blerjes
        g.setColor(new Color(20, 18, 26, 230));
        g.fillRect(0, 0, GJERESIA, 55);

        g.setColor(new Color(100, 250, 120));
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString(String.format("Buxheti: €%.2f", buxheti), 20, 33);

        g.setColor(Color.YELLOW);
        g.drawString("Reputacioni: " + Math.max(0, reputacioni) + "%", 185, 33);

        // Opsionet e punësimit dhe zhbllokimit me tastierë
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(kaKamerier ? Color.GRAY : Color.CYAN);
        g.drawString(kaKamerier ? "[1] Kamerieri: AKTIV" : "[1] Punëso Kamerier (€60)", 360, 24);

        g.setColor(kaKuzhinier ? Color.GRAY : Color.ORANGE);
        g.drawString(kaKuzhinier ? "[2] Kuzhinieri: AKTIV" : "[2] Punëso Kuzhinier (€80)", 360, 44);

        String emriKuzhines = merrEmrinEKuzhinesTjeter();
        g.setColor(niveliKuzhines >= 5 ? Color.GRAY : new Color(255, 150, 255));
        g.drawString(emriKuzhines, 590, 33);

        // Shiriti i poshtëm me udhëzime
        g.setColor(new Color(20, 18, 26, 230));
        g.fillRect(0, LARTESIA - 45, GJERESIA, 45);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.drawString(mesazhiAktiv, 25, LARTESIA - 17);
    }

    private String merrEmrinEKuzhinesTjeter() {
        switch (niveliKuzhines) {
            case 1: return "[3] Zhblloko Itali: Tiramisu (€50)";
            case 2: return "[3] Zhblloko Francë: Croissant (€90)";
            case 3: return "[3] Zhblloko Meksikë: Tacos (€140)";
            case 4: return "[3] Zhblloko Japoni: Sushi (€200)";
            default: return "Të gjitha Kuzhinat e Hapura!";
        }
    }

    private void vizatoGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, GJERESIA, LARTESIA);
        g.setColor(Color.RED);
        g.setFont(new Font("Segoe UI", Font.BOLD, 48));
        g.drawString("RESTORANTI U MBYLL!", GJERESIA / 2 - 240, LARTESIA / 2 - 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        g.drawString("Klientë të shërbyer: " + klientetESherbyer + " | Shtyp R për të rifilluar", GJERESIA / 2 - 210, LARTESIA / 2 + 30);
    }

    // ==================== KLASAT NDIHMËSE ====================

    private class Tavolina3D {
        int id;
        double x, y;
        boolean eHapur;
        double cmimiNdertimit;
        boolean kaKlient = false;
        String porosia = "";
        double fitimiPorosise = 0;
        double durimi = 0;
        double durimiMax = 18;

        public Tavolina3D(int id, double x, double y, boolean eHapur, double cmimiNdertimit) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.eHapur = eHapur;
            this.cmimiNdertimit = cmimiNdertimit;
        }

        public void ulKlientTeRi(int niveli) {
            this.kaKlient = true;
            this.durimiMax = 18;
            this.durimi = this.durimiMax;

            int zgjedhja = random.nextInt(niveli);
            switch (zgjedhja) {
                case 0: porosia = "Cappuccino"; fitimiPorosise = 4.00; break;
                case 1: porosia = "Tiramisu (Itali)"; fitimiPorosise = 7.50; break;
                case 2: porosia = "Croissant (Francë)"; fitimiPorosise = 11.00; break;
                case 3: porosia = "Tacos (Meksikë)"; fitimiPorosise = 16.00; break;
                default: porosia = "Sushi (Japoni)"; fitimiPorosise = 24.00; break;
            }
        }
    }

    private class Teksti3D {
        String teksti;
        double x, y;
        Color ngjyra;
        int jeta = 60;

        public Teksti3D(String teksti, double x, double y, Color ngjyra) {
            this.teksti = teksti;
            this.x = x;
            this.y = y;
            this.ngjyra = ngjyra;
        }
    }

    private class Kontrolluesi extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) lart = true;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) poshte = true;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) majtas = true;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) djathtas = true;

            if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E) {
                ndervepro();
            }

            // [1] Punëso Kamerierin
            if (k == KeyEvent.VK_1 && !kaKamerier) {
                if (buxheti >= 60) {
                    buxheti -= 60;
                    kaKamerier = true;
                    mesazhiAktiv = "Punësove Kamerierin! Ai tani shërben tavolinat automatikisht!";
                } else {
                    mesazhiAktiv = "Duhen €60 për të punësuar Kamerierin!";
                }
            }

            // [2] Punëso Kuzhinierin
            if (k == KeyEvent.VK_2 && !kaKuzhinier) {
                if (buxheti >= 80) {
                    buxheti -= 80;
                    kaKuzhinier = true;
                    mesazhiAktiv = "Punësove Kuzhinierin! Ai gatuan në kuzhinë dhe shton +€3.50 për çdo pjatë!";
                } else {
                    mesazhiAktiv = "Duhen €80 për të punësuar Kuzhinierin!";
                }
            }

            // [3] Zhblloko Kuzhinat e Botës
            if (k == KeyEvent.VK_3 && niveliKuzhines < 5) {
                double[] cmimet = {0, 50, 90, 140, 200};
                double cmimi = cmimet[niveliKuzhines];
                if (buxheti >= cmimi) {
                    buxheti -= cmimi;
                    niveliKuzhines++;
                    mesazhiAktiv = "Zhbllokove kuzhinën e re! Klientët tani porosisin pjata të shtrenjta!";
                } else {
                    mesazhiAktiv = "Duhen €" + (int) cmimi + " për të zhbllokuar kuzhinën e re!";
                }
            }

            // [R] Rifillo lojën nëse humbet
            if (k == KeyEvent.VK_R && reputacioni <= 0) {
                buxheti = 35.00;
                reputacioni = 100;
                klientetESherbyer = 0;
                niveliKuzhines = 1;
                kaKamerier = false;
                kaKuzhinier = false;
                pjataNeDore = null;
                inicializoTavolinat();
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) lart = false;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) poshte = false;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) majtas = false;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) djathtas = false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame dritarja = new JFrame("Restoranti 3D Tycoon - Java");
            dritarja.add(new Restoranti3D());
            dritarja.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            dritarja.setResizable(false);
            dritarja.pack();
            dritarja.setLocationRelativeTo(null);
            dritarja.setVisible(true);
        });
    }
}