
import model.*;
import depo.*;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static Kitaplik kitaplik;
    private static KitapDeposu depo;

    public static void main(String[] args) {

        System.out.println("BPR217 Ödev 5 | Berrak Su ÖZCAN | 250053422");

        depo = new CsvKitapDeposu();

        try {
            List<Kitap> kitaplar = depo.kitaplariYukle();
            List<OkumaOturumu> oturumlar = depo.oturumlariYukle();

            kitaplik = new Kitaplik(kitaplar, oturumlar);

        } catch (IOException hata) {
            System.out.println("Dosya yükleme hatası: " + hata.getMessage());
            kitaplik = new Kitaplik(new ArrayList<>(), new ArrayList<>());
        }

        boolean devam = true;

        while (devam) {
            try {
                menuGoster();

                int secim = Integer.parseInt(scanner.nextLine());

                switch (secim) {
                    case 1 -> kitapEkle();
                    case 2 -> kitaplariListele();
                    case 3 -> kitaplariFiltrele();
                    case 4 -> oturumEkle();
                    case 5 -> puanVer();
                    case 6 -> istatistikler();
                    case 7 -> kitapSil();
                    case 8 -> kaydet();
                    case 0 -> {
                        kaydet();
                        devam = false;
                        System.out.println("Programdan çıkılıyor.");
                    }
                    default -> System.out.println("Geçersiz seçim!");
                }

            } catch (NumberFormatException hata) {
                System.out.println("Lütfen sayı giriniz.");
            } catch (Exception hata) {
                System.out.println("Hata: " + hata.getMessage());
            }
        }

        scanner.close();
    }

    private static void menuGoster() {
        System.out.println("\n===== OKUMA GÜNLÜĞÜ =====");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkle() {

        System.out.print("Kitap kodu (KT-001): ");
        String kod = scanner.nextLine();

        System.out.print("Kitap başlığı: ");
        String baslik = scanner.nextLine();

        System.out.print("Yazar: ");
        String yazar = scanner.nextLine();

        System.out.println("Türler: ROMAN, BILIM, TARIH, KISISEL_GELISIM, DIGER");
        System.out.print("Tür: ");
        Tur tur = Tur.valueOf(scanner.nextLine().trim().toUpperCase());

        System.out.print("Sayfa sayısı: ");
        int sayfa = Integer.parseInt(scanner.nextLine());

        Kitap kitap = new Kitap(kod, baslik, yazar, tur, sayfa);

        kitaplik.kitapEkle(kitap);

        System.out.println("Kitap başarıyla eklendi.");
    }

    private static void kitaplariListele() {

        System.out.println("1) Başlığa göre");
        System.out.println("2) Önce türe sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre büyükten küçüğe");

        int secim = Integer.parseInt(scanner.nextLine());

        List<Kitap> liste;

        switch (secim) {
            case 1 -> liste = kitaplik.sirala(
                    Comparator.comparing(Kitap::getBaslik)
            );

            case 2 -> liste = kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur)
                            .thenComparing(Kitap::getBaslik)
            );

            case 3 -> liste = kitaplik.sirala(
                    Comparator.comparingInt(Kitap::getSayfaSayisi)
                            .reversed()
            );

            default -> {
                System.out.println("Geçersiz seçim.");
                return;
            }
        }

        liste.forEach(System.out::println);
    }

    private static void kitaplariFiltrele() {

        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Türe göre");
        System.out.println("4) Yazara göre");

        int secim = Integer.parseInt(scanner.nextLine());

        Predicate<Kitap> kosul;

        switch (secim) {
            case 1 -> kosul =
                    kitap -> kitap.getDurum() == OkumaDurumu.BITTI;

            case 2 -> kosul =
                    kitap -> kitap.getSayfaSayisi() > 300;

            case 3 -> {
                System.out.print("Tür: ");
                Tur tur = Tur.valueOf(scanner.nextLine().trim().toUpperCase());
                kosul = kitap -> kitap.getTur() == tur;
            }

            case 4 -> {
                System.out.print("Yazar adı: ");
                String aranan = scanner.nextLine().toLowerCase();
                kosul = kitap ->
                        kitap.getYazar().toLowerCase().contains(aranan);
            }

            default -> {
                System.out.println("Geçersiz seçim.");
                return;
            }
        }

        kitaplik.filtrele(kosul).forEach(System.out::println);
    }

    private static void oturumEkle() {

        System.out.print("Kitap kodu: ");
        String kod = scanner.nextLine();

        System.out.print("Tarih (yyyy-aa-gg), boş bırakabilirsiniz: ");
        String tarihMetni = scanner.nextLine();

        LocalDate tarih = tarihMetni.isBlank()
                ? LocalDate.now()
                : LocalDate.parse(tarihMetni);

        System.out.print("Okunan sayfa: ");
        int sayfa = Integer.parseInt(scanner.nextLine());

        kitaplik.oturumEkle(kod, tarih, sayfa);

        System.out.println("Okuma oturumu eklendi.");
    }

    private static void puanVer() {

        System.out.print("Kitap kodu: ");
        String kod = scanner.nextLine();

        System.out.print("Puan (1-5): ");
        int puan = Integer.parseInt(scanner.nextLine());

        kitaplik.puanVer(kod, puan);

        System.out.println("Puan başarıyla verildi.");
    }

    private static void istatistikler() {

        List<Kitap> kitaplar = kitaplik.getKitaplar();
        List<OkumaOturumu> oturumlar = kitaplik.getOturumlar();

        System.out.println("Toplam kitap: " + kitaplar.size());

        for (OkumaDurumu durum : OkumaDurumu.values()) {
            long sayi = kitaplar.stream()
                    .filter(kitap -> kitap.getDurum() == durum)
                    .count();

            System.out.println(durum + ": " + sayi);
        }

        System.out.println("\nTür bazında okunan sayfalar:");

        kitaplik.turBazindaOkunanSayfa().forEach(
                (tur, sayfa) ->
                        System.out.println(tur + ": " + sayfa)
        );

        if (oturumlar.isEmpty()) {
            System.out.println("Henüz okuma oturumu yok.");
        } else {

            Map<String, List<OkumaOturumu>> gruplar =
                    kitaplik.kitapBazindaOturumlar();

            String enCokOkunanKod = null;
            int enCokSayfa = 0;

            for (Map.Entry<String, List<OkumaOturumu>> entry
                    : gruplar.entrySet()) {

                int toplam = entry.getValue().stream()
                        .mapToInt(OkumaOturumu::okunanSayfa)
                        .sum();

                if (toplam > enCokSayfa) {
                    enCokSayfa = toplam;
                    enCokOkunanKod = entry.getKey();
                }
            }

            System.out.println("En çok sayfa okunan kitap: "
                    + enCokOkunanKod + " (" + enCokSayfa + " sayfa)");
        }

        List<Kitap> puanliKitaplar = new ArrayList<>();

        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI
                    && kitap.getPuan() > 0) {
                puanliKitaplar.add(kitap);
            }
        }

        if (puanliKitaplar.isEmpty()) {
            System.out.println("Henüz puan verilmiş kitap yok.");
        } else {
            double ortalama = puanliKitaplar.stream()
                    .mapToInt(Kitap::getPuan)
                    .average()
                    .orElse(0);

            System.out.println("Ortalama puan: " + ortalama);
        }
    }

    private static void kitapSil() {

        System.out.print("Silinecek kitap kodu: ");
        String kod = scanner.nextLine();

        kitaplik.kitapSil(kod);

        System.out.println("Kitap ve oturumları silindi.");
    }

    private static void kaydet() {

        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());

            System.out.println("Veriler başarıyla kaydedildi.");

        } catch (IOException hata) {
            System.out.println("Kaydetme hatası: " + hata.getMessage());
        }
    }
}
