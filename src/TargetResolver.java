package src;

import java.util.ArrayList;
import java.util.List;

public final class TargetResolver {
    public static final int EN_FAZLA_HEDEF = 1024;
    private static final String HOSTNAME_KALIBI =
            "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(\\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$";

    private TargetResolver() {}

    public static List<String> cozumle(String girdi) {
        List<String> hedefler = new ArrayList<>();
        if (girdi == null || girdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Hedef bos olamaz");
        }
        String temiz = girdi.trim();
        if (temiz.contains("/")) {
            String[] parca = temiz.split("/", -1);
            if (parca.length != 2) {
                throw new IllegalArgumentException("Gecersiz CIDR: " + temiz);
            }
            long agAdresi = ipv4Oku(parca[0]);
            int onek = onekOku(parca[1]);
            long mask = onek == 0 ? 0L : (0xFFFFFFFFL << (32 - onek)) & 0xFFFFFFFFL;
            long ag = agAdresi & mask;
            long toplam = 1L << (32 - onek);
            long ilk;
            long adet;
            if (onek <= 30) {
                ilk = ag + 1;
                adet = toplam - 2;
            } else {
                ilk = ag;
                adet = toplam;
            }
            if (adet > EN_FAZLA_HEDEF) {
                throw new IllegalArgumentException(
                        "Cok fazla hedef: /" + onek + " icinde " + adet + " adres var, en fazla " + EN_FAZLA_HEDEF);
            }
            for (long i = 0; i < adet; i++) {
                hedefler.add(ipYaz(ilk + i));
            }
            return hedefler;
        }
        if (temiz.contains(":")) {
            throw new IllegalArgumentException("Sadece IPv4 ve alan adi destekleniyor: " + temiz);
        }
        if (temiz.matches("[0-9.]+")) {
            ipv4Oku(temiz);
            hedefler.add(temiz);
            return hedefler;
        }
        if (temiz.length() > 253 || !temiz.matches(HOSTNAME_KALIBI)) {
            throw new IllegalArgumentException("Gecersiz alan adi: " + temiz);
        }
        hedefler.add(temiz);
        return hedefler;
    }

    public static long ipv4Oku(String ip) {
        String[] parca = ip.split("\\.", -1);
        if (parca.length != 4) {
            throw new IllegalArgumentException("Gecersiz IPv4: " + ip);
        }
        long sonuc = 0;
        for (String p : parca) {
            if (!p.matches("[0-9]{1,3}")) {
                throw new IllegalArgumentException("Gecersiz IPv4: " + ip);
            }
            int deger = Integer.parseInt(p);
            if (deger > 255) {
                throw new IllegalArgumentException("Gecersiz IPv4: " + ip);
            }
            sonuc = (sonuc << 8) | deger;
        }
        return sonuc;
    }

    public static int onekOku(String deger) {
        if (!deger.matches("[0-9]{1,2}")) {
            throw new IllegalArgumentException("Gecersiz CIDR oneki: " + deger);
        }
        int onek = Integer.parseInt(deger);
        if (onek > 32) {
            throw new IllegalArgumentException("CIDR oneki 0-32 arasinda olmali: " + onek);
        }
        return onek;
    }

    public static String ipYaz(long adres) {
        return ((adres >> 24) & 0xFF) + "." + ((adres >> 16) & 0xFF) + "." + ((adres >> 8) & 0xFF) + "." + (adres & 0xFF);
    }
}
