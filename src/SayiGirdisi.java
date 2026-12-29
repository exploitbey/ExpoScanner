package src;

public final class SayiGirdisi {
    private SayiGirdisi() {}

    public static int oku(String girdi, int varsayilan, int altSinir, int ustSinir, String ad) {
        String temiz = girdi == null ? "" : girdi.trim();
        if (temiz.isEmpty()) {
            return varsayilan;
        }
        int deger;
        try {
            deger = Integer.parseInt(temiz);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(ad + " sayi olmali: " + temiz);
        }
        if (deger < altSinir || deger > ustSinir) {
            throw new IllegalArgumentException(ad + " " + altSinir + "-" + ustSinir + " arasinda olmali: " + deger);
        }
        return deger;
    }
}
