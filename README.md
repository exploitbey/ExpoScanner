# ExpoScanner

Selamlar, Turkhackteam için hazırladığım basit ama hızlı bir port tarama aracı (Port Scanner). 
Java'da thread (iş parçacığı) kullanarak tarama hızını bayağı arttırdım. Klasik for döngüsüyle taramaktan çok daha hızlı ve pratik.

## Nasıl Kullanılır?
Bilgisayarınızda java kurulu olmalı (JDK 11 veya üzeri yeterli). Kaynak dosyaları derleyip çalıştırın:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out src.PortScanner
```

Terminalde sırayla şunları sorar:

1. **Hedef:** Tek IP (`127.0.0.1`), alan adı (`example.com`) ya da CIDR bloğu (`192.168.1.0/29`). CIDR'de ağ ve yayın adresleri taranmaz; `/31` ve `/32` olduğu gibi alınır. Tek seferde en fazla 1024 hedef, toplamda en fazla 2.000.000 hedef-port kombinasyonu.
2. **Portlar:** `1-1000`, `22,80,443`, `1-100,443` gibi aralık ve virgüllü liste birlikte yazılabilir. Portlar 1-65535 arasında olmalı.
3. **Thread:** Aynı anda çalışacak iş parçacığı sayısı, 1-500 arası. Boş bırakırsan 50 kullanılır, hız için 50-100 arası iyi.
4. **Zaman aşımı:** Bağlantı ve banner okuma için milisaniye cinsinden süre, 100-30000 arası. Boş bırakırsan 2000 ms.

Açık portlar `hedef:port` biçiminde listelenir. SSH, FTP, SMTP gibi ilk mesajı kendisi gönderen servislerde ilk satır da portun yanına eklenir:

```text
[+] Acik port -> 127.0.0.1:80
[+] Acik port -> example.com:22 | SSH-2.0-OpenSSH_9.6
```

### Örnek çalıştırma

```text
$ java -cp out src.PortScanner
...
Hedef IP, site veya CIDR (orn 127.0.0.1, example.com, 192.168.1.0/29): 127.0.0.1
Portlar (orn 1-1000, 22,80,443): 79-81,443
Thread (Hiz - Onerilen 50-100 arasi, bos birakirsan 50): 50
Zaman asimi ms (bos birakirsan 2000): 1500

>> Tarama baslatiliyor: 127.0.0.1 (1 hedef)
>> Lutfen bekleyin, sonuclar hazirlaniyor...

[+] Acik port -> 127.0.0.1:80

-----------------------------------
Tarama bitti!
Toplam gecen sure: 1522 ms
Toplam buldugum acik port: 1
-----------------------------------
```

Kendini geliştirmek isteyenler kodları alıp istediği gibi kurcalayabilir. Yeni başladığım için çok karmaşık yapılara girmeden temel düzeyde tutmaya çalıştım.

-TurkHackTeam
