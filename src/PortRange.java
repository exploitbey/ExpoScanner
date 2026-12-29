package src;

import java.util.ArrayList;
import java.util.List;

public final class PortRange {
    private PortRange() {}

    public static List<Integer> parse(String girdi) {
        List<Integer> portlar = new ArrayList<>();
        if (girdi == null) {
            return portlar;
        }
        String temiz = girdi.trim();
        if (temiz.isEmpty()) {
            return portlar;
        }
        for (String parca : temiz.split(",")) {
            String p = parca.trim();
            if (p.isEmpty()) {
                continue;
            }
            if (p.contains("-")) {
                String[] uc = p.split("-", -1);
                if (uc.length != 2) {
                    throw new IllegalArgumentException("Gecersiz port araligi: " + p);
                }
                int bas = portOku(uc[0].trim());
                int bit = portOku(uc[1].trim());
                if (bas > bit) {
                    throw new IllegalArgumentException("Baslangic portu bitisten buyuk: " + p);
                }
                for (int i = bas; i <= bit; i++) {
                    portlar.add(i);
                }
            } else {
                portlar.add(portOku(p));
            }
        }
        return portlar;
    }

    public static int portOku(String deger) {
        int port;
        try {
            port = Integer.parseInt(deger);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port sayi degil: " + deger);
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port 1-65535 arasinda olmali: " + port);
        }
        return port;
    }
}
