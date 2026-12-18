
package model;

import java.time.LocalDate;

public record OkumaOturumu(
        String kitapKodu,
        LocalDate tarih,
        int okunanSayfa
) {

    public OkumaOturumu {
        if (kitapKodu == null || !kitapKodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu.");
        }

        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }

        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa pozitif olmalıdır.");
        }
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        try {
            String[] alanlar = satir.split(";", -1);

            if (alanlar.length != 3) {
                throw new IllegalArgumentException("Eksik veya fazla alan.");
            }

            return new OkumaOturumu(
                    alanlar[0],
                    LocalDate.parse(alanlar[1]),
                    Integer.parseInt(alanlar[2])
            );

        } catch (RuntimeException hata) {
            throw new IllegalArgumentException(
                    "Bozuk okuma oturumu: " + hata.getMessage());
        }
    }
}

