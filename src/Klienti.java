import java.util.List;
import java.util.Random;

public class Klienti {
    private String emriKlientit;
    private String porosia;
    private double cmimi;
    private double kostoja;
    private int durimi;
    private int durimiMaksimal;

    private static final String[] EMRAT = {
        "Arben", "Elira", "Dritan", "Sara", "Luan", "Vesa", "Besnik", "Era", "Mateo", "Sofia"
    };

    public Klienti(int niveliKafenese, MenujaBotes menuja) {
        Random rand = new Random();
        this.emriKlientit = EMRAT[rand.nextInt(EMRAT.length)];

        // Merr vetëm artikujt që lojtari i ka blerë/zhbllokuar
        List<String> artikujt = menuja.merrArtikujtAktiv();
        this.porosia = artikujt.get(rand.nextInt(artikujt.size()));

        // Vendos çmimin dhe koston sipas porosisë
        switch (this.porosia) {
            case "Espresso":
                this.cmimi = 2.00; this.kostoja = 0.50; break;
            case "Macchiato":
                this.cmimi = 2.50; this.kostoja = 0.70; break;
            case "Cappuccino":
                this.cmimi = 3.50; this.kostoja = 1.00; break;
            case "Tiramisu (Itali)":
                this.cmimi = 6.50; this.kostoja = 2.00; break;
            case "Croissant (Francë)":
                this.cmimi = 8.00; this.kostoja = 2.50; break;
            case "Tacos (Meksikë)":
                this.cmimi = 12.00; this.kostoja = 3.50; break;
            case "Sushi (Japoni)":
                this.cmimi = 18.00; this.kostoja = 5.00; break;
        }

        // Ushqimet speciale u japin klientëve pak më shumë durim
        int bonusDurimi = (this.cmimi > 5.0) ? 3 : 0;
        this.durimiMaksimal = Math.max(7, 13 - (niveliKafenese / 2)) + bonusDurimi;
        this.durimi = this.durimiMaksimal;
    }

    public void ulDurimin() {
        if (durimi > 0) durimi--;
    }

    public boolean kaIkur() {
        return durimi <= 0;
    }

    public String getEmriKlientit() { return emriKlientit; }
    public String getPorosia() { return porosia; }
    public double getCmimi() { return cmimi; }
    public double getKostoja() { return kostoja; }
    public int getDurimi() { return durimi; }
    public int getDurimiMaksimal() { return durimiMaksimal; }
}