import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotaJashtme3D {

    public static class Makina3D {
        public double x, z;
        public double shpejtesia;
        public Color ngjyra;
        public boolean eshteKlient;
        public boolean kaLeshaurKlientin = false;
        public int kohaQendrimit = 0;

        public Makina3D(double x, double z, double shpejtesia, Color ngjyra, boolean eshteKlient) {
            this.x = x;
            this.z = z;
            this.shpejtesia = shpejtesia;
            this.ngjyra = ngjyra;
            this.eshteKlient = eshteKlient;
        }
    }

    private List<Makina3D> makinat = new ArrayList<>();
    private Random random = new Random();
    private Color[] ngjyratMakinave = {
        new Color(200, 40, 40), new Color(40, 110, 210), new Color(230, 180, 30),
        new Color(50, 55, 65), new Color(235, 235, 240), new Color(45, 160, 85)
    };

    public BotaJashtme3D() {
        // Një makinë fillestare në rrugë
        makinat.add(new Makina3D(-700, -240, 5.2, Color.RED, false));
    }

    // Përditëson trafikun dhe kthen TRUE nëse një makinë sapo ndaloi dhe zbriti një klient!
    public boolean perditeso(boolean kaTavolineTeLire) {
        boolean zbritiKlient = false;

        // Shto makina të reja në rrugë herë pas here
        if (random.nextInt(140) == 0 && makinat.size() < 5) {
            boolean sjellKlient = kaTavolineTeLire && random.nextBoolean();
            double zRruga = sjellKlient ? -155 : (random.nextBoolean() ? -240 : -320);
            double shpejt = sjellKlient ? 4.5 : (5.0 + random.nextDouble() * 3.0);
            Color ngj = ngjyratMakinave[random.nextInt(ngjyratMakinave.length)];
            makinat.add(new Makina3D(-850, zRruga, shpejt, ngj, sjellKlient));
        }

        for (Makina3D m : makinat) {
            if (m.eshteKlient && !m.kaLeshaurKlientin && Math.abs(m.x - 0) < 15) {
                // Ndalon para derës së restorantit (-155 në Z, 0 në X)
                m.kohaQendrimit++;
                if (m.kohaQendrimit == 30) {
                    zbritiKlient = true; // Klienti zbret nga makina!
                }
                if (m.kohaQendrimit > 85) {
                    m.kaLeshaurKlientin = true; // Makina niset përsëri
                }
            } else {
                m.x += m.shpejtesia;
            }
        }

        makinat.removeIf(m -> m.x > 950);
        return zbritiKlient;
    }

    // Vizaton Qiellin, Trotuarin, Rrugën me Asfalt dhe Makinat 3D
    public void vizatoBotenJashtme(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle) {
        // 1. Qielli dhe bari/toka në horizont
        Point pHorizont = Objektet3D.projekto(0, 0, 1000, gjer, lart);
        int hy = Math.max(0, Math.min(lart, pHorizont.y));

        // Qielli blu me gradient
        GradientPaint gpQiell = new GradientPaint(0, 0, new Color(65, 135, 220), 0, hy, new Color(175, 215, 250));
        g.setPaint(gpQiell);
        g.fillRect(0, 0, gjer, hy);

        // Toka e jashtme (bari i gjelbër)
        g.setColor(new Color(65, 125, 55));
        g.fillRect(0, hy, gjer, lart - hy);

        // 2. Trotuari para restorantit (z nga 40 deri -100)
        vizatoSiperfaqe3D(g, gjer, lart, camX, camZ, camAngle, -900, -100, 900, 40, new Color(165, 165, 172));

        // 3. Rruga me asfalt (z nga -100 deri -380)
        vizatoSiperfaqe3D(g, gjer, lart, camX, camZ, camAngle, -900, -380, 900, -100, new Color(42, 44, 50));

        // Vijat e bardha të mesit të rrugës
        for (int rx = -800; rx < 800; rx += 120) {
            vizatoSiperfaqe3D(g, gjer, lart, camX, camZ, camAngle, rx, -245, rx + 60, -235, Color.WHITE);
        }

        // 4. Pemë dekorative 3D buzë rrugës
        vizatoPeme3D(g, gjer, lart, camX, camZ, camAngle, -450, -60);
        vizatoPeme3D(g, gjer, lart, camX, camZ, camAngle, 450, -60);
        vizatoPeme3D(g, gjer, lart, camX, camZ, camAngle, -320, -430);
        vizatoPeme3D(g, gjer, lart, camX, camZ, camAngle, 320, -430);

        // 5. Makinat / Qerret 3D në rrugë
        for (Makina3D m : makinat) {
            double[] cPos = Objektet3D.neKamer(m.x, m.z, camX, camZ, camAngle);
            if (cPos[1] > 20) {
                vizatoMakine3D(g, gjer, lart, camX, camZ, camAngle, m.x, m.z, m.ngjyra);
            }
        }
    }

    private void vizatoSiperfaqe3D(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle,
                                   double x1, double z1, double x2, double z2, Color ngjyra) {
        double[] c1 = Objektet3D.neKamer(x1, z1, camX, camZ, camAngle);
        double[] c2 = Objektet3D.neKamer(x2, z1, camX, camZ, camAngle);
        double[] c3 = Objektet3D.neKamer(x2, z2, camX, camZ, camAngle);
        double[] c4 = Objektet3D.neKamer(x1, z2, camX, camZ, camAngle);

        if (c1[1] <= 10 && c2[1] <= 10 && c3[1] <= 10 && c4[1] <= 10) return;

        Point p1 = Objektet3D.projekto(c1[0], -95, Math.max(12, c1[1]), gjer, lart);
        Point p2 = Objektet3D.projekto(c2[0], -95, Math.max(12, c2[1]), gjer, lart);
        Point p3 = Objektet3D.projekto(c3[0], -95, Math.max(12, c3[1]), gjer, lart);
        Point p4 = Objektet3D.projekto(c4[0], -95, Math.max(12, c4[1]), gjer, lart);

        g.setColor(ngjyra);
        g.fillPolygon(new int[]{p1.x, p2.x, p3.x, p4.x}, new int[]{p1.y, p2.y, p3.y, p4.y}, 4);
    }

    private void vizatoMakine3D(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle, double mx, double mz, Color ngjyra) {
        // Rrotat 3D poshtë
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx - 42, -95, mz - 26, 22, 18, 10, Color.BLACK, Color.DARK_GRAY);
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx + 42, -95, mz - 26, 22, 18, 10, Color.BLACK, Color.DARK_GRAY);
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx - 42, -95, mz + 26, 22, 18, 10, Color.BLACK, Color.DARK_GRAY);
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx + 42, -95, mz + 26, 22, 18, 10, Color.BLACK, Color.DARK_GRAY);

        // Shasia e poshtme e makinës (135 x 28 x 62)
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx, -83, mz, 135, 28, 62, ngjyra.brighter(), ngjyra);

        // Kabina lart (75 x 24 x 54)
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx - 8, -55, mz, 75, 24, 54, ngjyra, new Color(160, 215, 245));

        // Dritat e përparme të verdha
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx + 68, -75, mz - 18, 4, 8, 10, Color.YELLOW, Color.ORANGE);
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, mx + 68, -75, mz + 18, 4, 8, 10, Color.YELLOW, Color.ORANGE);
    }

    private void vizatoPeme3D(Graphics2D g, int gjer, int lart, double camX, double camZ, double camAngle, double px, double pz) {
        // Trungu i pemës
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, px, -95, pz, 22, 75, 22, new Color(90, 55, 30), new Color(70, 40, 20));
        // Kurora e gjelbër
        Objektet3D.vizatoKuboid3D(g, gjer, lart, camX, camZ, camAngle, px, -20, pz, 75, 65, 75, new Color(55, 165, 65), new Color(35, 130, 45));
    }
}