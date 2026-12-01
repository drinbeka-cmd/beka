public class Stafi {
    private int numriKameriereve = 0;
    private int numriKuzhinierve = 0;

    public static final double CMIMI_KAMERIERIT = 50.00;
    public static final double CMIMI_KUZHINIERIT = 75.00;
    public static final int MAX_STAF = 3;

    public boolean punesoKamerier() {
        if (numriKameriereve < MAX_STAF) {
            numriKameriereve++;
            return true;
        }
        return false;
    }

    public boolean punesoKuzhinier() {
        if (numriKuzhinierve < MAX_STAF) {
            numriKuzhinierve++;
            return true;
        }
        return false;
    }

    // Sa % shans ka çdo sekondë që kamerierët të shërbejnë një tavolinë vetë
    public int merrShansinESherbimitAutomatik() {
        return numriKameriereve * 22; // 1 kamerier = 22% çdo sekondë, 3 kamerierë = 66%
    }

    // Sa euro bonus shton kuzhinieri për çdo pjatë të shërbyer
    public double merrBonusinEKuzhinierit() {
        return numriKuzhinierve * 1.25;
    }

    public int getNumriKameriereve() { return numriKameriereve; }
    public int getNumriKuzhinierve() { return numriKuzhinierve; }
}