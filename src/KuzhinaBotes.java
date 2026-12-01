import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KuzhinaBotes {
    public static class Pjata {
        public String emri;
        public String shteti;
        public double cmimiShitjes;
        public double kostojaPerberesve;

        public Pjata(String emri, String shteti, double cmimiShitjes, double kostojaPerberesve) {
            this.emri = emri;
            this.shteti = shteti;
            this.cmimiShitjes = cmimiShitjes;
            this.kostojaPerberesve = kostojaPerberesve;
        }

        public double merrFitiminNeto() {
            return cmimiShitjes - kostojaPerberesve;
        }
    }

    private boolean usaHapur = true;      // FALAS në fillim
    private boolean italiaHapur = false;  // €120
    private boolean francaHapur = false;  // €280
    private boolean japoniaHapur = false; // €550

    private Random random = new Random();

    public List<Pjata> merrMenyneAktive() {
        List<Pjata> menyja = new ArrayList<>();
        if (usaHapur) {
            menyja.add(new Pjata("USA Burger & Fries", "USA", 8.50, 2.50));
        }
        if (italiaHapur) {
            menyja.add(new Pjata("Pasta & Pizza", "Itali", 16.00, 4.50));
        }
        if (francaHapur) {
            menyja.add(new Pjata("French Steak", "Francë", 32.00, 9.00));
        }
        if (japoniaHapur) {
            menyja.add(new Pjata("Wagyu Sushi Set", "Japoni", 58.00, 15.00));
        }
        return menyja;
    }

    public Pjata merrPorosiTeRastit() {
        List<Pjata> lista = merrMenyneAktive();
        return lista.get(random.nextInt(lista.size()));
    }

    public String merrEmrinEKuzhinesTjeter() {
        if (!italiaHapur) return "Itali: Pasta/Pizza (€120)";
        if (!francaHapur) return "Francë: Steak (€280)";
        if (!japoniaHapur) return "Japoni: Sushi (€550)";
        return "Të gjitha Kuzhinat!";
    }

    public double merrKostonEKuzhinesTjeter() {
        if (!italiaHapur) return 120.00;
        if (!francaHapur) return 280.00;
        if (!japoniaHapur) return 550.00;
        return 0;
    }

    public boolean zhbllokoKuzhinenTjeter() {
        if (!italiaHapur) { italiaHapur = true; return true; }
        if (!francaHapur) { francaHapur = true; return true; }
        if (!japoniaHapur) { japoniaHapur = true; return true; }
        return false;
    }
}