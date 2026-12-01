import java.awt.*;
import java.util.List;

public class MenyjaGatimit {
    private boolean eHapur = false;
    private List<KuzhinaBotes.Pjata> pjatatDisponueshme;

    public void hap(List<KuzhinaBotes.Pjata> pjatat) {
        this.pjatatDisponueshme = pjatat;
        this.eHapur = true;
    }

    public void mbyll() {
        this.eHapur = false;
    }

    public boolean eshteEHapur() {
        return eHapur;
    }

    // Zgjedhja me tastierë (1, 2, 3, 4)
    public KuzhinaBotes.Pjata zgjidhMeNumer(int indeksi) {
        if (!eHapur || pjatatDisponueshme == null) return null;
        if (indeksi >= 0 && indeksi < pjatatDisponueshme.size()) {
            eHapur = false;
            return pjatatDisponueshme.get(indeksi);
        }
        return null;
    }

    // Zgjedhja me klikim të mausit
    public KuzhinaBotes.Pjata zgjidhMeKlikim(int mouseX, int mouseY, int gjerEkrani, int lartEkrani) {
        if (!eHapur || pjatatDisponueshme == null) return null;

        int w = 420;
        int h = 320;
        int x = (gjerEkrani - w) / 2;
        int y = (lartEkrani - h) / 2;

        // Kontrollo nëse u klikua butoni "X" për ta mbyllur
        if (mouseX >= x + w - 45 && mouseX <= x + w - 10 && mouseY >= y + 10 && mouseY <= y + 40) {
            eHapur = false;
            return null;
        }

        // Kontrollo klikimin te secila pjatë
        for (int i = 0; i < pjatatDisponueshme.size(); i++) {
            int btnY = y + 75 + (i * 55);
            if (mouseX >= x + 25 && mouseX <= x + w - 25 && mouseY >= btnY && mouseY <= btnY + 45) {
                eHapur = false;
                return pjatatDisponueshme.get(i);
            }
        }
        return null;
    }

    public void vizato(Graphics2D g, int gjerEkrani, int lartEkrani) {
        if (!eHapur || pjatatDisponueshme == null) return;

        // Sfondi i errët gjysmë-transparent
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, gjerEkrani, lartEkrani);

        int w = 420;
        int h = 320;
        int x = (gjerEkrani - w) / 2;
        int y = (lartEkrani - h) / 2;

        // Kutia e Menysë
        g.setColor(new Color(38, 32, 46));
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(new Color(255, 205, 80));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x, y, w, h, 20, 20);
        g.setStroke(new BasicStroke(1));

        // Titulli
        g.setColor(new Color(255, 215, 90));
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("ZGJIDH ÇFARË TË GATUASH", x + 25, y + 38);

        // Butoni X për ta mbyllur
        g.setColor(new Color(200, 50, 50));
        g.fillRoundRect(x + w - 45, y + 12, 32, 28, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("X", x + w - 34, y + 31);

        // Lista e pjatave të zhbllokuara
        for (int i = 0; i < pjatatDisponueshme.size(); i++) {
            KuzhinaBotes.Pjata p = pjatatDisponueshme.get(i);
            int btnY = y + 75 + (i * 55);

            g.setColor(new Color(65, 55, 80));
            g.fillRoundRect(x + 25, btnY, w - 50, 45, 12, 12);
            g.setColor(new Color(140, 120, 170));
            g.drawRoundRect(x + 25, btnY, w - 50, 45, 12, 12);

            // Numri dhe Emri i Pjatës
            g.setColor(Color.CYAN);
            g.setFont(new Font("Arial", Font.BOLD, 15));
            g.drawString("[" + (i + 1) + "] " + p.emri, x + 40, btnY + 28);

            // Fitimi i pjatës djathtas
            g.setColor(new Color(100, 245, 120));
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(String.format("+€%.2f", p.merrFitiminNeto()), x + w - 105, btnY + 28);
        }

        // Udhëzimi poshtë
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.ITALIC, 12));
        g.drawString("Kliko me maus ose shtyp tastin 1-4 (ESC për ta mbyllur)", x + 45, y + h - 15);
    }
}