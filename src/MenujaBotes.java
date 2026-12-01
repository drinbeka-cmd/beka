import java.util.ArrayList;
import java.util.List;

public class MenujaBotes {
    private boolean italianeEBlere = false;
    private boolean francezeEBlere = false;
    private boolean meksikaneEBlere = false;
    private boolean japonezeEBlere = false;

    public static final double CMIMI_ITALIANE = 40.00;
    public static final double CMIMI_FRANCEZE = 80.00;
    public static final double CMIMI_MEKSIKANE = 140.00;
    public static final double CMIMI_JAPONEZE = 220.00;

    // Kthen listën e të gjitha artikujve që kafeneja ka të zhbllokuara tani
    public List<String> merrArtikujtAktiv() {
        List<String> lista = new ArrayList<>();
        // Pijet bazë të kafenesë (gjithmonë të hapura)
        lista.add("Espresso");
        lista.add("Macchiato");
        lista.add("Cappuccino");

        // Pjatat e zhbllokuara
        if (italianeEBlere) {
            lista.add("Tiramisu (Itali)");
        }
        if (francezeEBlere) {
            lista.add("Croissant (Francë)");
        }
        if (meksikaneEBlere) {
            lista.add("Tacos (Meksikë)");
        }
        if (japonezeEBlere) {
            lista.add("Sushi (Japoni)");
        }
        return lista;
    }

    public boolean blijeKuzhinen(String emriKuzhines) {
        switch (emriKuzhines) {
            case "Italiane":
                if (!italianeEBlere) { italianeEBlere = true; return true; }
                break;
            case "Franceze":
                if (!francezeEBlere) { francezeEBlere = true; return true; }
                break;
            case "Meksikane":
                if (!meksikaneEBlere) { meksikaneEBlere = true; return true; }
                break;
            case "Japoneze":
                if (!japonezeEBlere) { japonezeEBlere = true; return true; }
                break;
        }
        return false;
    }

    public boolean eshteEBlere(String emriKuzhines) {
        switch (emriKuzhines) {
            case "Italiane": return italianeEBlere;
            case "Franceze": return francezeEBlere;
            case "Meksikane": return meksikaneEBlere;
            case "Japoneze": return japonezeEBlere;
            default: return false;
        }
    }
}