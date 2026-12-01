import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class TeksturaReale {

    public static final TexturePaint PARKET_DRURI;
    public static final TexturePaint MERMER_BARDHE;
    public static final TexturePaint INOX_METAL;
    public static final TexturePaint DRU_TAVOLINE;
    public static final TexturePaint ASFALT_REAL;
    public static final TexturePaint BAR_NATYRAL;

    static {
        PARKET_DRURI = krijoParketDruri();
        MERMER_BARDHE = krijoMermer();
        INOX_METAL = krijoInox();
        DRU_TAVOLINE = krijoDruTavoline();
        ASFALT_REAL = krijoAsfalt();
        BAR_NATYRAL = krijoBarNatyral();
    }

    private static TexturePaint krijoParketDruri() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(42);

        g.setColor(new Color(125, 82, 48));
        g.fillRect(0, 0, 128, 128);

        // Dërrasa parketi me fibra natyrale
        for (int y = 0; y < 128; y += 32) {
            int nuanca = r.nextInt(18) - 9;
            g.setColor(new Color(125 + nuanca, 82 + nuanca, 48 + nuanca));
            g.fillRect(0, y, 128, 31);

            // Vijat e fibrave të drurit
            g.setColor(new Color(95, 58, 30, 70));
            for (int i = 0; i < 12; i++) {
                int fy = y + r.nextInt(30);
                g.drawLine(0, fy, 128, fy + (r.nextInt(3) - 1));
            }
            // Bashkimi i dërrasave
            g.setColor(new Color(65, 38, 18));
            g.drawLine(0, y + 31, 128, y + 31);
            g.drawLine((y * 2) % 128, y, (y * 2) % 128, y + 31);
        }
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 128, 128));
    }

    private static TexturePaint krijoMermer() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(99);

        g.setColor(new Color(228, 226, 222));
        g.fillRect(0, 0, 128, 128);

        // Damarë mermeri
        g.setColor(new Color(185, 182, 178, 90));
        for (int i = 0; i < 18; i++) {
            int x1 = r.nextInt(128), y1 = r.nextInt(128);
            g.drawLine(x1, y1, x1 + r.nextInt(50) - 25, y1 + r.nextInt(50) - 25);
        }
        g.setColor(new Color(160, 158, 155));
        g.drawRect(0, 0, 127, 127);
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 128, 128));
    }

    private static TexturePaint krijoInox() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(7);

        for (int y = 0; y < 64; y++) {
            int v = 165 + r.nextInt(25);
            g.setColor(new Color(v, v + 4, v + 10));
            g.drawLine(0, y, 64, y);
        }
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 64, 64));
    }

    private static TexturePaint krijoDruTavoline() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(15);

        g.setColor(new Color(110, 65, 32));
        g.fillRect(0, 0, 64, 64);
        for (int y = 0; y < 64; y += 2) {
            int d = r.nextInt(20) - 10;
            g.setColor(new Color(110 + d, 65 + d, 32 + d));
            g.drawLine(0, y, 64, y);
        }
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 64, 64));
    }

    private static TexturePaint krijoAsfalt() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(55);

        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                int v = 42 + r.nextInt(18);
                img.setRGB(x, y, new Color(v, v + 2, v + 5).getRGB());
            }
        }
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 64, 64));
    }

    private static TexturePaint krijoBarNatyral() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Random r = new Random(88);

        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                int gVal = 105 + r.nextInt(32);
                img.setRGB(x, y, new Color(52 + r.nextInt(15), gVal, 42 + r.nextInt(12)).getRGB());
            }
        }
        g.dispose();
        return new TexturePaint(img, new Rectangle(0, 0, 64, 64));
    }
}