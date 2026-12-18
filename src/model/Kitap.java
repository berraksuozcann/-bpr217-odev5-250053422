
package model;

public class Kitap {

    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar,
                 Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi,
                OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar,
                 Tur tur, int sayfaSayisi,
                 OkumaDurumu durum, int puan) {

        if (kitapKodu == null || !kitapKodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Kitap kodu KT-001 biçiminde olmalıdır.");
        }

        if (baslik == null || baslik.trim().isBlank()
                || baslik.contains(";")) {
            throw new IllegalArgumentException("Geçersiz kitap başlığı.");
        }

        if (yazar == null || yazar.trim().isBlank()
                || yazar.contains(";")) {
            throw new IllegalArgumentException("Geçersiz yazar adı.");
        }

        if (tur == null || durum == null) {
            throw new IllegalArgumentException("Tür ve durum boş olamaz.");
        }

        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1-3000 arasında olmalıdır.");
        }

        if (puan < 0 || puan > 5
                || (durum != OkumaDurumu.BITTI && puan != 0)) {
            throw new IllegalArgumentException("Geçersiz kitap puanı.");
        }

        this.kitapKodu = kitapKodu;
        this.baslik = baslik.trim();
        this.yazar = yazar.trim();
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public void setDurum(OkumaDurumu durum) {
        this.durum = durum;
    }

    public void setPuan(int puan) {
        if (durum != OkumaDurumu.BITTI || puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Yalnızca biten kitaplara 1-5 puan verilebilir.");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + baslik + ";" + yazar + ";"
                + tur.name() + ";" + sayfaSayisi + ";"
                + durum.name() + ";" + puan;
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        try {
            String[] alanlar = satir.split(";", -1);

            if (alanlar.length != 7) {
                throw new IllegalArgumentException("Eksik veya fazla alan.");
            }

            return new Kitap(
                    alanlar[0],
                    alanlar[1],
                    alanlar[2],
                    Tur.valueOf(alanlar[3]),
                    Integer.parseInt(alanlar[4]),
                    OkumaDurumu.valueOf(alanlar[5]),
                    Integer.parseInt(alanlar[6])
            );

        } catch (RuntimeException hata) {
            throw new IllegalArgumentException(
                    "Bozuk kitap satırı: " + hata.getMessage());
        }
    }

    @Override
    public String toString() {
        return kitapKodu + " | " + baslik + " | " + yazar
                + " | " + tur.getGorunenAd()
                + " | " + sayfaSayisi + " sayfa | "
                + durum + " | Puan: " + puan;
    }
}

