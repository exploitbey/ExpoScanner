package src;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class BannerGrabber {
    private static final int EN_FAZLA_UZUNLUK = 120;

    private BannerGrabber() {}

    public static String bannerAl(String hedef, int port, int zamanAsimiMs) {
        try (Socket soket = new Socket()) {
            soket.connect(new InetSocketAddress(hedef, port), zamanAsimiMs);
            soket.setSoTimeout(zamanAsimiMs);
            BufferedReader okuyucu = new BufferedReader(
                    new InputStreamReader(soket.getInputStream(), StandardCharsets.ISO_8859_1));
            String satir = okuyucu.readLine();
            if (satir == null) {
                return "";
            }
            String temiz = satir.replaceAll("[\\p{Cntrl}&&[^\\t]]", "").trim();
            if (temiz.length() > EN_FAZLA_UZUNLUK) {
                return temiz.substring(0, EN_FAZLA_UZUNLUK) + "...";
            }
            return temiz;
        } catch (Exception e) {
            return "";
        }
    }
}
