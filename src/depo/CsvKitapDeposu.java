
package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {

    private final Path kitapDosyasi =
            Path.of("veri", "kitaplar.csv");

    private final Path oturumDosyasi =
            Path.of("veri", "oturumlar.csv");

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar)
            throws IOException {

        Files.createDirectories(kitapDosyasi.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(
                kitapDosyasi, StandardCharsets.UTF_8)) {

            writer.write("kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan");
            writer.newLine();

            for (Kitap kitap : kitaplar) {
                writer.write(kitap.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {

        List<Kitap> kitaplar = new ArrayList<>();

        if (!Files.exists(kitapDosyasi)) {
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                kitapDosyasi, StandardCharsets.UTF_8)) {

            String satir;

            while ((satir = reader.readLine()) != null) {
                satirNo++;

                if (satirNo == 1 || satir.isBlank()) {
                    continue;
                }

                try {
                    kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("kitaplar.csv " + satirNo
                            + ". satır atlandı: " + hata.getMessage());
                }
            }
        }

        System.out.println("Yüklenen kitap: " + yuklenen
                + " | Atlanan satır: " + atlanan);

        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar)
            throws IOException {

        Files.createDirectories(oturumDosyasi.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(
                oturumDosyasi, StandardCharsets.UTF_8)) {

            writer.write("kitapKodu;tarih;okunanSayfa");
            writer.newLine();

            for (OkumaOturumu oturum : oturumlar) {
                writer.write(oturum.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle()
            throws IOException {

        List<OkumaOturumu> oturumlar = new ArrayList<>();

        if (!Files.exists(oturumDosyasi)) {
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                oturumDosyasi, StandardCharsets.UTF_8)) {

            String satir;

            while ((satir = reader.readLine()) != null) {
                satirNo++;

                if (satirNo == 1 || satir.isBlank()) {
                    continue;
                }

                try {
                    oturumlar.add(
                            OkumaOturumu.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("oturumlar.csv " + satirNo
                            + ". satır atlandı: " + hata.getMessage());
                }
            }
        }

        System.out.println("Yüklenen oturum: " + yuklenen
                + " | Atlanan satır: " + atlanan);

        return oturumlar;
    }
}
