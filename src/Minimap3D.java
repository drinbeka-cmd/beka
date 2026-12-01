import java.awt.*;
import java.util.List;

public class Minimap3D {

    public static void vizato(Graphics2D g, int gjerEkrani, double camX, double camZ, double camAngle,
                              boolean kaKamerier, double kamX, double kamZ,
                              List<LojaRestoranti3D.Tavolina3D> tavolinat, double maxZ) {
        int mapW = 155;
        int mapH = 165;
        int mx = gjerEkrani - mapW - 15;
        int my = 65;

        // Sfondi i radarit
        g.setColor(new Color(18, 20, 28, 225));
        g.fillRoundRect(mx, my, mapW, mapH, 14, 14);
        g.setColor(new Color(255, 215, 90));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(mx, my, mapW, mapH, 14, 14);
        g.setStroke(new BasicStroke(1));

        // Korniza e brendshme e sallës së restorantit
        int pad = 14;
        int innerW = mapW - 2 * pad;
        int innerH = mapH - 2 * pad - 14;
        int innerX = mx + pad;
        int innerY = my + pad + 14;

        g.setColor(new Color(45, 48, 60));
        g.fillRect(innerX, innerY, innerW, innerH);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(innerX, innerY, innerW, innerH);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.drawString("HARTA E RESTORANTIT", mx + 18, my + 14);

        // Funksion ndihmës për të kthyer (wx, wz) në pikselë brenda Minimap-it
        // wx është [-380, 380], wz është [40, maxZ]
        // 1. Soba (x=40, z=600)
        Point pSoba = neHarte(40, 600, innerX, innerY, innerW, innerH, maxZ);
        g.setColor(Color.ORANGE);
        g.fillRect(pSoba.x - 10, pSoba.y - 4, 20, 8);
        g.setColor(Color.BLACK);
        g.drawString("S", pSoba.x - 3, pSoba.y + 3);

        // 2. Koshi (x=-160, z=600)
        Point pKoshi = neHarte(-160, 600, innerX, innerY, innerW, innerH, maxZ);
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(pKoshi.x - 5, pKoshi.y - 4, 10, 8);

        // 3. Tavolinat
        for (LojaRestoranti3D.Tavolina3D t : tavolinat) {
            Point pt = neHarte(t.x, t.z, innerX, innerY, innerW, innerH, maxZ);
            if (!t.eHapur) {
                g.setColor(new Color(100, 100, 110));
                g.drawOval(pt.x - 5, pt.y - 5, 10, 10);
            } else {
                g.setColor(t.kaKlient ? Color.RED : (t.kaPjateTePiste ? Color.YELLOW : new Color(70, 220, 100)));
                g.fillOval(pt.x - 6, pt.y - 6, 12, 12);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 9));
                g.drawString(String.valueOf(t.id), pt.x - 3, pt.y + 3);
            }
        }

        // 4. Kamerieri
        if (kaKamerier) {
            Point pk = neHarte(kamX, kamZ, innerX, innerY, innerW, innerH, maxZ);
            g.setColor(Color.CYAN);
            g.fillOval(pk.x - 5, pk.y - 5, 10, 10);
        }

        // 5. Ti (Shefi) me konin e drejtimit të syve
        Point pShefi = neHarte(camX, camZ, innerX, innerY, innerW, innerH, maxZ);

        // Koni i fushës së shikimit
        int rrezeShikimi = 22;
        int x1 = pShefi.x + (int) (Math.sin(camAngle - 0.35) * rrezeShikimi);
        int y1 = pShefi.y - (int) (Math.cos(camAngle - 0.35) * rrezeShikimi);
        int x2 = pShefi.x + (int) (Math.sin(camAngle + 0.35) * rrezeShikimi);
        int y2 = pShefi.y - (int) (Math.cos(camAngle + 0.35) * rrezeShikimi);

        g.setColor(new Color(255, 255, 150, 90));
        g.fillPolygon(new int[]{pShefi.x, x1, x2}, new int[]{pShefi.y, y1, y2}, 3);

        // Pika jeshile e shefit
        g.setColor(new Color(80, 255, 120));
        g.fillOval(pShefi.x - 5, pShefi.y - 5, 10, 10);
        g.setColor(Color.BLACK);
        g.drawOval(pShefi.x - 5, pShefi.y - 5, 10, 10);
    }

    private static Point neHarte(double wx, double wz, int ix, int iy, int iw, int ih, double maxZ) {
        double normX = (wx + 380.0) / 760.0; // 0.0 deri 1.0
        double normZ = (wz - 40.0) / (maxZ - 40.0); // 0.0 deri 1.0
        int sx = ix + (int) (Math.max(0, Math.min(1, normX)) * iw);
        int sy = iy + ih - (int) (Math.max(0, Math.min(1, normZ)) * ih);
        return new Point(sx, sy);
    }
}