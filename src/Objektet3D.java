import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Objektet3D {

    private static final double FOV = 520.0;

    // Strukturë për një faqe 3D (Polygon) që renditet sipas thellësisë
    private static class Faqe3D {
        Polygon poly;
        Color ngjyra;
        double thellesiaMesatare;

        public Faqe3D(Polygon poly, Color ngjyra, double thellesiaMesatare) {
            this.poly = poly;
            this.ngjyra = ngjyra;
            this.thellesiaMesatare = thellesiaMesatare;
        }
    }

    // Vizaton një KUBOID 3D të vërtetë (me 6 faqe që rrotullohen në hapësirë)
    public static void vizatoKuboid3D(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle,
                                      double cx, double yPoshte, double cz, double gjerX, double lartY, double thellZ,
                                      Color ngjyraSiper, Color ngjyraAnesore) {
        double hx = gjerX / 2.0;
        double hz = thellZ / 2.0;
        double ySiper = yPoshte + lartY;

        double[][] kulmetBote = {
            {cx - hx, yPoshte, cz - hz}, // 0: poshtë-majtas-para
            {cx + hx, yPoshte, cz - hz}, // 1: poshtë-djathtas-para
            {cx + hx, yPoshte, cz + hz}, // 2: poshtë-djathtas-mbrapa
            {cx - hx, yPoshte, cz + hz}, // 3: poshtë-majtas-mbrapa
            {cx - hx, ySiper,  cz - hz}, // 4: lart-majtas-para
            {cx + hx, ySiper,  cz - hz}, // 5: lart-djathtas-para
            {cx + hx, ySiper,  cz + hz}, // 6: lart-djathtas-mbrapa
            {cx - hx, ySiper,  cz + hz}  // 7: lart-majtas-mbrapa
        };

        double[][] kCam = new double[8][3];
        Point[] pEkrani = new Point[8];
        for (int i = 0; i < 8; i++) {
            double[] xz = neKamer(kulmetBote[i][0], kulmetBote[i][2], camX, camZ, camAngle);
            kCam[i][0] = xz[0];
            kCam[i][1] = kulmetBote[i][1];
            kCam[i][2] = xz[1];
            if (kCam[i][2] <= 10) return;
            pEkrani[i] = projekto(kCam[i][0], kCam[i][1], kCam[i][2], gjer, lart);
        }

        List<Faqe3D> faqet = new ArrayList<>();

        int[][] indeksetFaqeve = {
            {4, 5, 6, 7}, // Sipër
            {0, 1, 5, 4}, // Përpara
            {2, 3, 7, 6}, // Mbrapa
            {3, 0, 4, 7}, // Majtas
            {1, 2, 6, 5}  // Djathtas
        };

        Color[] ngjyratFaqeve = {
            ngjyraSiper,
            ngjyraAnesore,
            ngjyraAnesore.darker(),
            ngjyraAnesore.darker(),
            ngjyraAnesore.brighter()
        };

        for (int f = 0; f < indeksetFaqeve.length; f++) {
            int[] idx = indeksetFaqeve[f];
            Polygon poly = new Polygon();
            double zSum = 0;
            for (int v : idx) {
                poly.addPoint(pEkrani[v].x, pEkrani[v].y);
                zSum += kCam[v][2];
            }
            faqet.add(new Faqe3D(poly, ngjyratFaqeve[f], zSum / 4.0));
        }

        faqet.sort(Comparator.comparingDouble(f -> -f.thellesiaMesatare));

        for (Faqe3D f : faqet) {
            g.setColor(f.ngjyra);
            g.fillPolygon(f.poly);
            g.setColor(new Color(0, 0, 0, 70));
            g.drawPolygon(f.poly);
        }
    }

    // Dyshemeja dhe Tavani vetëm BRENDA restorantit (z nga 40 deri maxZ)
    public static void vizatoDyshemeDheTavanBrendshem(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle, double maxZ, Color ngjyraMurit, Color ngjyraDyshemese) {
        double[] c1 = neKamer(-380, 40, camX, camZ, camAngle);
        double[] c2 = neKamer(380, 40, camX, camZ, camAngle);
        double[] c3 = neKamer(380, maxZ, camX, camZ, camAngle);
        double[] c4 = neKamer(-380, maxZ, camX, camZ, camAngle);

        if (c1[1] <= 10 && c2[1] <= 10 && c3[1] <= 10 && c4[1] <= 10) return;

        Point p1 = projekto(c1[0], -95, Math.max(12, c1[1]), gjer, lart);
        Point p2 = projekto(c2[0], -95, Math.max(12, c2[1]), gjer, lart);
        Point p3 = projekto(c3[0], -95, Math.max(12, c3[1]), gjer, lart);
        Point p4 = projekto(c4[0], -95, Math.max(12, c4[1]), gjer, lart);

        g.setColor(ngjyraDyshemese);
        g.fillPolygon(new int[]{p1.x, p2.x, p3.x, p4.x}, new int[]{p1.y, p2.y, p3.y, p4.y}, 4);

        Point t1 = projekto(c1[0], 115, Math.max(12, c1[1]), gjer, lart);
        Point t2 = projekto(c2[0], 115, Math.max(12, c2[1]), gjer, lart);
        Point t3 = projekto(c3[0], 115, Math.max(12, c3[1]), gjer, lart);
        Point t4 = projekto(c4[0], 115, Math.max(12, c4[1]), gjer, lart);

        g.setColor(ngjyraMurit.darker().darker());
        g.fillPolygon(new int[]{t1.x, t2.x, t3.x, t4.x}, new int[]{t1.y, t2.y, t3.y, t4.y}, 4);
    }

    // Muret 3D me dritare panoramike
    public static void vizatoMurMeDritare(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle,
                                          double x1, double z1, double x2, double z2, Color ngjyraMurit, boolean kaDritare) {
        double[] c1 = neKamer(x1, z1, camX, camZ, camAngle);
        double[] c2 = neKamer(x2, z2, camX, camZ, camAngle);
        if (c1[1] <= 10 && c2[1] <= 10) return;

        Point p1Bot = projekto(c1[0], -95, c1[1], gjer, lart);
        Point p1Top = projekto(c1[0], 115, c1[1], gjer, lart);
        Point p2Bot = projekto(c2[0], -95, c2[1], gjer, lart);
        Point p2Top = projekto(c2[0], 115, c2[1], gjer, lart);

        g.setColor(ngjyraMurit);
        g.fillPolygon(new int[]{p1Bot.x, p2Bot.x, p2Top.x, p1Top.x}, new int[]{p1Bot.y, p2Bot.y, p2Top.y, p1Top.y}, 4);
        g.setColor(ngjyraMurit.darker().darker());
        g.drawPolygon(new int[]{p1Bot.x, p2Bot.x, p2Top.x, p1Top.x}, new int[]{p1Bot.y, p2Bot.y, p2Top.y, p1Top.y}, 4);

        if (kaDritare && c1[1] > 40 && c2[1] > 40) {
            double midX = (x1 + x2) / 2.0;
            double midZ = (z1 + z2) / 2.0;
            double dX = (x2 - x1) * 0.28;
            double dZ = (z2 - z1) * 0.28;

            double[] w1 = neKamer(midX - dX, midZ - dZ, camX, camZ, camAngle);
            double[] w2 = neKamer(midX + dX, midZ + dZ, camX, camZ, camAngle);

            if (w1[1] > 20 && w2[1] > 20) {
                Point wp1B = projekto(w1[0], -15, w1[1], gjer, lart);
                Point wp1T = projekto(w1[0], 75, w1[1], gjer, lart);
                Point wp2B = projekto(w2[0], -15, w2[1], gjer, lart);
                Point wp2T = projekto(w2[0], 75, w2[1], gjer, lart);

                g.setColor(new Color(135, 200, 250, 140)); // Xham gjysmë-transparent
                g.fillPolygon(new int[]{wp1B.x, wp2B.x, wp2T.x, wp1T.x}, new int[]{wp1B.y, wp2B.y, wp2T.y, wp1T.y}, 4);
                g.setColor(new Color(60, 40, 25));
                g.setStroke(new BasicStroke(3));
                g.drawPolygon(new int[]{wp1B.x, wp2B.x, wp2T.x, wp1T.x}, new int[]{wp1B.y, wp2B.y, wp2T.y, wp1T.y}, 4);
                g.setStroke(new BasicStroke(1));
            }
        }
    }

    // Muri i hyrjes (z=40) me Derë të Hapur në mes (-65 deri +65) dhe Xhama Panoramikë!
    public static void vizatoMurinEHyrjesMeDere(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle, Color ngjyraMurit) {
        vizatoMurMeDritare(g, gjer, lart, camX, camZ, camAngle, -380, 40, -65, 40, ngjyraMurit, true);
        vizatoMurMeDritare(g, gjer, lart, camX, camZ, camAngle, 65, 40, 380, 40, ngjyraMurit, true);

        double[] c1 = neKamer(-65, 40, camX, camZ, camAngle);
        double[] c2 = neKamer(65, 40, camX, camZ, camAngle);
        if (c1[1] > 10 && c2[1] > 10) {
            Point p1B = projekto(c1[0], 45, c1[1], gjer, lart);
            Point p1T = projekto(c1[0], 115, c1[1], gjer, lart);
            Point p2B = projekto(c2[0], 45, c2[1], gjer, lart);
            Point p2T = projekto(c2[0], 115, c2[1], gjer, lart);

            g.setColor(ngjyraMurit);
            g.fillPolygon(new int[]{p1B.x, p2B.x, p2T.x, p1T.x}, new int[]{p1B.y, p2B.y, p2T.y, p1T.y}, 4);

            g.setColor(Color.GREEN);
            g.setFont(new Font("Arial", Font.BOLD, Math.max(10, (int) (14 * FOV / c1[1]))));
            g.drawString("HYRJA / OPEN", (p1B.x + p2B.x) / 2 - 35, (p1B.y + p2B.y) / 2 - 8);
        }
    }

    // Sobë 3D Volumetrike me Vatra, Aspirator dhe Tym/Avull
    public static void vizatoSobeReale(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle,
                                       double wx, double wz, boolean poGatuan, double progresi, boolean eDjegur, long kohaAnimacionit) {
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -95, wz, 140, 65, 70, new Color(40, 44, 52), new Color(135, 145, 158));

        Color ngjyraZjarrit = poGatuan ? new Color(255, 75, 20) : new Color(25, 25, 30);
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx - 35, -30, wz - 15, 28, 3, 24, ngjyraZjarrit, Color.DARK_GRAY);
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx + 35, -30, wz - 15, 28, 3, 24, ngjyraZjarrit, Color.DARK_GRAY);
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx - 35, -30, wz + 15, 28, 3, 24, ngjyraZjarrit, Color.DARK_GRAY);
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx + 35, -30, wz + 15, 28, 3, 24, ngjyraZjarrit, Color.DARK_GRAY);

        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, 55, wz, 150, 22, 75, new Color(160, 168, 178), new Color(115, 122, 132));
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, 77, wz, 55, 38, 45, new Color(140, 148, 158), new Color(105, 112, 122));

        double[] camPos = neKamer(wx, wz, camX, camZ, camAngle);
        if (camPos[1] <= 15) return;

        Point pTop = projekto(camPos[0], -15, camPos[1], gjer, lart);
        double shkalla = FOV / camPos[1];

        if (poGatuan) {
            for (int i = 0; i < 4; i++) {
                int offset = (int) ((kohaAnimacionit / 25 + i * 18) % 60);
                int tymY = pTop.y - 10 - offset;
                int tymX = pTop.x + (int) (Math.sin((kohaAnimacionit / 200.0) + i) * 14);
                int rrezja = (int) ((14 + offset / 4) * shkalla);

                g.setColor(eDjegur ? new Color(30, 30, 30, 160 - offset * 2) : new Color(255, 255, 255, 150 - offset * 2));
                g.fillOval(tymX - rrezja / 2, tymY - rrezja / 2, rrezja, rrezja);
            }

            int barW = Math.max(70, (int) (130 * shkalla));
            g.setColor(new Color(20, 20, 25, 220));
            g.fillRoundRect(pTop.x - barW / 2, pTop.y - 45, barW, 14, 6, 6);
            g.setColor(eDjegur ? Color.RED : (progresi >= 100 ? Color.GREEN : Color.ORANGE));
            int fillW = (int) Math.min(barW - 4, (progresi / 100.0) * (barW - 4));
            g.fillRoundRect(pTop.x - barW / 2 + 2, pTop.y - 43, fillW, 10, 4, 4);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, Math.max(11, (int) (14 * shkalla))));
        g.drawString("SOBA [SPACE]", pTop.x - 42, pTop.y - 16);
    }

    // Kosh 3D Volumetrik
    public static void vizatoKoshReal(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle, double wx, double wz) {
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -95, wz, 46, 52, 46, new Color(40, 42, 48), new Color(130, 138, 148));
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -43, wz, 50, 7, 50, new Color(55, 58, 65), new Color(35, 38, 42));

        double[] camPos = neKamer(wx, wz, camX, camZ, camAngle);
        if (camPos[1] > 15) {
            Point pTop = projekto(camPos[0], -30, camPos[1], gjer, lart);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, Math.max(10, (int) (13 * FOV / camPos[1]))));
            g.drawString("KOSHI", pTop.x - 20, pTop.y - 8);
        }
    }

    // Tavolinë 3D e Vërtetë me 4 këmbë, sipërfaqe druri/mbulesë dhe Karrige 3D
    public static void vizatoTavolineReale(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle,
                                           double wx, double wz, boolean kaPjateTePiste) {
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -95, wz + 35, 42, 28, 38, new Color(130, 75, 35), new Color(95, 50, 20));
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -67, wz + 50, 42, 38, 8, new Color(110, 60, 25), new Color(85, 45, 18));

        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -95, wz, 36, 5, 36, new Color(40, 40, 45), new Color(25, 25, 30));
        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -90, wz, 14, 42, 14, new Color(50, 50, 55), new Color(30, 30, 35));

        vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -48, wz, 96, 6, 86, new Color(248, 245, 238), new Color(120, 70, 35));

        if (kaPjateTePiste) {
            vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, wx, -42, wz, 26, 4, 26, new Color(150, 115, 75), Color.LIGHT_GRAY);
            double[] camPos = neKamer(wx, wz, camX, camZ, camAngle);
            if (camPos[1] > 15) {
                Point pTop = projekto(camPos[0], -28, camPos[1], gjer, lart);
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString("Pastro [SPACE]", pTop.x - 38, pTop.y - 8);
            }
        }
    }

    // Njeri Real i Detajuar
    public static void vizatoNjeriReal(Graphics2D g, int gjer, int lart, double rx, double rz,
                                        Color bluza, Color pantallonat, Color lekura, boolean kapeleShefi,
                                        boolean iMerzitur, String etiketa, long kohaAnimacionit, boolean poEcen) {
        Point baza = projekto(rx, -95, rz, gjer, lart);
        double shkalla = FOV / rz;

        int gjerTrupi = (int) (46 * shkalla);
        int lartKembet = (int) (54 * shkalla);
        int lartTrupi = (int) (50 * shkalla);
        int madhesiaKokes = (int) (30 * shkalla);

        int xQendra = baza.x;
        int yDysheme = baza.y;

        int levizjaKembes = poEcen ? (int) (Math.sin(kohaAnimacionit / 90.0) * 6 * shkalla) : 0;

        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(xQendra - gjerTrupi / 2 - 5, yDysheme - 5, gjerTrupi + 10, 11);

        int gjerKembe = Math.max(5, gjerTrupi / 3);
        g.setColor(pantallonat);
        g.fillRoundRect(xQendra - gjerTrupi / 3 - gjerKembe / 2, yDysheme - lartKembet + levizjaKembes, gjerKembe, lartKembet - levizjaKembes, 4, 4);
        g.fillRoundRect(xQendra + gjerTrupi / 3 - gjerKembe / 2, yDysheme - lartKembet - levizjaKembes, gjerKembe, lartKembet + levizjaKembes, 4, 4);

        g.setColor(new Color(25, 25, 30));
        g.fillRoundRect(xQendra - gjerTrupi / 3 - gjerKembe / 2 - 1, yDysheme - 6, gjerKembe + 3, 6, 3, 3);
        g.fillRoundRect(xQendra + gjerTrupi / 3 - gjerKembe / 2 - 1, yDysheme - 6, gjerKembe + 3, 6, 3, 3);

        int yTrupi = yDysheme - lartKembet - lartTrupi;
        g.setColor(bluza);
        g.fillRoundRect(xQendra - gjerTrupi / 2, yTrupi, gjerTrupi, lartTrupi, 12, 12);

        if (gjerTrupi > 18) {
            g.setColor(new Color(255, 255, 255, 160));
            g.fillOval(xQendra - 2, yTrupi + lartTrupi / 4, 4, 4);
            g.fillOval(xQendra - 2, yTrupi + lartTrupi / 2, 4, 4);
        }

        int gjerKrahu = Math.max(5, gjerTrupi / 4);
        g.setColor(bluza.darker());
        g.fillRoundRect(xQendra - gjerTrupi / 2 - gjerKrahu + 2, yTrupi + 4, gjerKrahu, (int) (lartTrupi * 0.82), 6, 6);
        g.fillRoundRect(xQendra + gjerTrupi / 2 - 2, yTrupi + 4, gjerKrahu, (int) (lartTrupi * 0.82), 6, 6);

        g.setColor(lekura);
        g.fillOval(xQendra - gjerTrupi / 2 - gjerKrahu + 2, yTrupi + (int) (lartTrupi * 0.78), gjerKrahu, gjerKrahu);
        g.fillOval(xQendra + gjerTrupi / 2 - 2, yTrupi + (int) (lartTrupi * 0.78), gjerKrahu, gjerKrahu);

        int yKoka = yTrupi - madhesiaKokes - (int) (3 * shkalla);
        g.fillRect(xQendra - madhesiaKokes / 6, yTrupi - (int) (5 * shkalla), madhesiaKokes / 3, (int) (7 * shkalla));
        g.fillOval(xQendra - madhesiaKokes / 2, yKoka, madhesiaKokes, madhesiaKokes);

        if (kapeleShefi) {
            g.setColor(Color.WHITE);
            g.fillRect(xQendra - madhesiaKokes / 2, yKoka - madhesiaKokes / 3, madhesiaKokes, madhesiaKokes / 2);
            g.fillOval(xQendra - (int) (madhesiaKokes * 0.65), yKoka - (int) (madhesiaKokes * 0.68), (int) (madhesiaKokes * 1.3), madhesiaKokes / 2);
        } else {
            g.setColor(new Color(40, 28, 18));
            g.fillArc(xQendra - madhesiaKokes / 2 - 1, yKoka - 3, madhesiaKokes + 2, madhesiaKokes / 2 + 2, 0, 180);
        }

        if (madhesiaKokes >= 14) {
            int syriMadh = Math.max(3, madhesiaKokes / 6);
            g.setColor(Color.WHITE);
            g.fillOval(xQendra - madhesiaKokes / 4 - syriMadh / 2, yKoka + madhesiaKokes / 3, syriMadh, syriMadh - 1);
            g.fillOval(xQendra + madhesiaKokes / 4 - syriMadh / 2, yKoka + madhesiaKokes / 3, syriMadh, syriMadh - 1);

            g.setColor(Color.BLACK);
            g.fillOval(xQendra - madhesiaKokes / 4, yKoka + madhesiaKokes / 3 + 1, Math.max(2, syriMadh / 2), Math.max(2, syriMadh / 2));
            g.fillOval(xQendra + madhesiaKokes / 4, yKoka + madhesiaKokes / 3 + 1, Math.max(2, syriMadh / 2), Math.max(2, syriMadh / 2));

            g.setColor(new Color(170, 50, 50));
            if (iMerzitur) {
                g.drawArc(xQendra - madhesiaKokes / 6, yKoka + (int) (madhesiaKokes * 0.65), madhesiaKokes / 3, madhesiaKokes / 5, 10, 160);
            } else {
                g.drawArc(xQendra - madhesiaKokes / 6, yKoka + (int) (madhesiaKokes * 0.55), madhesiaKokes / 3, madhesiaKokes / 5, 190, 160);
            }
        }

        if (!etiketa.isEmpty()) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString(etiketa, xQendra - 26, yKoka - 20);
        }
    }

    public static void vizatoUshqiminNeDore(Graphics2D g, int x, int y, String emriPjates, boolean eDjegur) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(x - 58, y - 12, 116, 38);
        g.setColor(Color.WHITE);
        g.fillOval(x - 55, y - 15, 110, 34);
        g.setColor(Color.LIGHT_GRAY);
        g.drawOval(x - 45, y - 11, 90, 26);

        if (eDjegur) {
            g.setColor(new Color(35, 35, 35));
            g.fillOval(x - 30, y - 8, 60, 20);
            return;
        }

        if (emriPjates.contains("Burger")) {
            g.setColor(new Color(210, 150, 70));
            g.fillOval(x - 35, y - 4, 38, 14);
            g.setColor(new Color(90, 45, 20));
            g.fillOval(x - 36, y - 8, 40, 10);
            g.setColor(Color.YELLOW);
            g.fillRect(x - 30, y - 9, 28, 5);
            g.setColor(new Color(60, 180, 60));
            g.fillOval(x - 35, y - 11, 38, 6);
            g.setColor(new Color(225, 165, 80));
            g.fillArc(x - 35, y - 18, 38, 16, 0, 180);

            g.setColor(new Color(245, 205, 50));
            for (int i = 0; i < 5; i++) {
                g.fillRect(x + 8 + i * 5, y - 8 + (i % 2) * 3, 4, 14);
            }
        } else if (emriPjates.contains("Pasta") || emriPjates.contains("Pizza")) {
            g.setColor(new Color(235, 185, 100));
            g.fillOval(x - 32, y - 10, 64, 22);
            g.setColor(new Color(200, 50, 40));
            g.fillOval(x - 26, y - 8, 52, 18);
            g.setColor(new Color(140, 25, 25));
            g.fillOval(x - 15, y - 4, 8, 6);
            g.fillOval(x + 5, y - 2, 8, 6);
            g.fillOval(x - 5, y + 2, 8, 6);
        } else if (emriPjates.contains("Steak")) {
            g.setColor(new Color(110, 45, 30));
            g.fillOval(x - 30, y - 9, 55, 20);
            g.setColor(new Color(60, 20, 15));
            g.drawLine(x - 20, y - 5, x - 5, y + 6);
            g.drawLine(x - 5, y - 5, x + 10, y + 6);
            g.setColor(new Color(60, 170, 70));
            g.fillOval(x + 15, y - 4, 18, 10);
        } else {
            g.setColor(new Color(30, 35, 40));
            for (int i = -1; i <= 1; i++) {
                g.fillOval(x + i * 22 - 9, y - 8, 18, 14);
                g.setColor(Color.WHITE);
                g.fillOval(x + i * 22 - 7, y - 7, 14, 11);
                g.setColor(new Color(255, 110, 80));
                g.fillOval(x + i * 22 - 4, y - 5, 8, 6);
                g.setColor(new Color(30, 35, 40));
            }
        }
    }

    public static double[] neKamer(double wx, double wz, double camX, double camZ, double camAngle) {
        double dx = wx - camX;
        double dz = wz - camZ;
        double sin = Math.sin(camAngle);
        double cos = Math.cos(camAngle);
        return new double[]{dx * cos - dz * sin, dx * sin + dz * cos};
    }

    public static Point projekto(double rx, double ry, double rz, int gjer, int lart) {
        if (rz <= 10) rz = 10;
        int sx = (int) (gjer / 2.0 + (rx * FOV) / rz);
        int sy = (int) (lart / 2.0 - (ry * FOV) / rz);
        return new Point(sx, sy);
    }
}