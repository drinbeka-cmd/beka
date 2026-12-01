import java.awt.Color;

public class Shtepia {
    private String emri;
    private String pershkrimi;
    private Color ngjyraMurit;
    private Color ngjyraDyshemese;
    private double buxhetiFillestar;
    private double bonusiFitimit;
    private int tavolinatFillestare;
    private int niveliZgjerimit = 1; // 1, 2, ose 3 (sa e madhe është shtëpia)

    public Shtepia(int opsioni) {
        switch (opsioni) {
            case 1:
                this.emri = "Shtëpia e Drurit (Komode)";
                this.pershkrimi = "Buxhet i lartë fillestar (€150), perfekte për ta nisur qetë.";
                this.ngjyraMurit = new Color(95, 65, 45);
                this.ngjyraDyshemese = new Color(160, 115, 75);
                this.buxhetiFillestar = 150.00;
                this.bonusiFitimit = 0.0;
                this.tavolinatFillestare = 2;
                break;
            case 2:
                this.emri = "Shtëpia Moderne e Qytetit";
                this.pershkrimi = "Buxhet €120, hapësirë më e madhe me 3 tavolina gati.";
                this.ngjyraMurit = new Color(55, 70, 90);
                this.ngjyraDyshemese = new Color(140, 150, 165);
                this.buxhetiFillestar = 120.00;
                this.bonusiFitimit = 1.50;
                this.tavolinatFillestare = 3;
                break;
            case 3:
                this.emri = "Vila Tradicionale me Gurë";
                this.pershkrimi = "Buxhet €90, ambient klasik që sjell +€3.00 bakshish/pjatë.";
                this.ngjyraMurit = new Color(85, 85, 80);
                this.ngjyraDyshemese = new Color(135, 125, 110);
                this.buxhetiFillestar = 90.00;
                this.bonusiFitimit = 3.00;
                this.tavolinatFillestare = 2;
                break;
            default:
                this.emri = "Lokal Luksoz Panoramik";
                this.pershkrimi = "Buxhet €60 (Sfidë!), por çdo pjatë jep +€6.00 fitim ekstra!";
                this.ngjyraMurit = new Color(40, 35, 50);
                this.ngjyraDyshemese = new Color(185, 155, 105);
                this.buxhetiFillestar = 60.00;
                this.bonusiFitimit = 6.00;
                this.tavolinatFillestare = 2;
                break;
        }
    }

    public double merrKostonEZgjerimit() {
        if (niveliZgjerimit == 1) return 160.00;
        if (niveliZgjerimit == 2) return 350.00;
        return 0;
    }

    public boolean zgjeroShtepine() {
        if (niveliZgjerimit < 3) {
            niveliZgjerimit++;
            return true;
        }
        return false;
    }

    public String getEmri() { return emri; }
    public String getPershkrimi() { return pershkrimi; }
    public Color getNgjyraMurit() { return ngjyraMurit; }
    public Color getNgjyraDyshemese() { return ngjyraDyshemese; }
    public double getBuxhetiFillestar() { return buxhetiFillestar; }
    public double getBonusiFitimit() { return bonusiFitimit; }
    public int getTavolinatFillestare() { return tavolinatFillestare; }
    public int getNiveliZgjerimit() { return niveliZgjerimit; }
}