package src;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class PortScanner {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        System.out.println("###################################");
        System.out.println("#                                 #");
        System.out.println("#          ExpoScanner            #");
        System.out.println("#                                 #");
        System.out.println("###################################");
        System.out.println();

        System.out.print("Hedef IP, site veya CIDR (orn 127.0.0.1, example.com, 192.168.1.0/29): ");
        String hedefGirdisi = scan.nextLine().trim();
        List<String> hedefler;
        try {
            hedefler = TargetResolver.cozumle(hedefGirdisi);
        } catch (IllegalArgumentException e) {
            System.out.println("Hatali hedef girisi: " + e.getMessage());
            scan.close();
            return;
        }

        System.out.print("Portlar (orn 1-1000, 22,80,443): ");
        List<Integer> portlar;
        try {
            portlar = PortRange.parse(scan.nextLine());
        } catch (IllegalArgumentException e) {
            System.out.println("Hatali port girisi: " + e.getMessage());
            scan.close();
            return;
        }
        if (portlar.isEmpty()) {
            System.out.println("Hic port girilmedi.");
            scan.close();
            return;
        }

        long gorevSayisi = (long) hedefler.size() * portlar.size();
        if (gorevSayisi > 2_000_000L) {
            System.out.println("Cok fazla hedef ve port kombinasyonu: " + gorevSayisi + " (en fazla 2000000)");
            scan.close();
            return;
        }

        System.out.print("Thread (Hiz - Onerilen 50-100 arasi, bos birakirsan 50): ");
        int threadSayisi;
        int zamanAsimi;
        try {
            threadSayisi = SayiGirdisi.oku(scan.nextLine(), 50, 1, 500, "Thread");
            System.out.print("Zaman asimi ms (bos birakirsan 2000): ");
            zamanAsimi = SayiGirdisi.oku(scan.nextLine(), 2000, 100, 30000, "Zaman asimi");
        } catch (IllegalArgumentException e) {
            System.out.println("Hatali ayar: " + e.getMessage());
            scan.close();
            return;
        }

        System.out.println("\n>> Tarama baslatiliyor: " + hedefGirdisi + " (" + hedefler.size() + " hedef)");
        System.out.println(">> Lutfen bekleyin, sonuclar hazirlaniyor...\n");

        ArrayList<String> acikPortlar = new ArrayList<>();
        ExecutorService havuz = Executors.newFixedThreadPool(threadSayisi);

        long sureBaslangic = System.currentTimeMillis();

        for (String hedef : hedefler) {
            for (int portNumarasi : portlar) {
                havuz.submit(() -> {
                    try {
                        Socket soket = new Socket();
                        soket.connect(new InetSocketAddress(hedef, portNumarasi), zamanAsimi);
                        soket.close();

                        String banner = BannerGrabber.bannerAl(hedef, portNumarasi, zamanAsimi);
                        String ek = banner.isEmpty() ? "" : " | " + banner;
                        System.out.println("[+] Acik port -> " + hedef + ":" + portNumarasi + ek);
                        synchronized(acikPortlar) {
                            acikPortlar.add(hedef + ":" + portNumarasi);
                        }
                    } catch (Exception e) {
                    }
                });
            }
        }

        havuz.shutdown();
        try {
            havuz.awaitTermination(10, TimeUnit.MINUTES);
        } catch (Exception e) {}

        long sureBitis = System.currentTimeMillis();
        long gecenZaman = sureBitis - sureBaslangic;

        System.out.println("\n-----------------------------------");
        System.out.println("Tarama bitti!");
        System.out.println("Toplam gecen sure: " + gecenZaman + " ms");
        System.out.println("Toplam buldugum acik port: " + acikPortlar.size());
        System.out.println("-----------------------------------");

        scan.close();
    }
}
