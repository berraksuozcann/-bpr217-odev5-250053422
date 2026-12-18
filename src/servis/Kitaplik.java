
package servis;

import model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

public class Kitaplik {

    private final List<Kitap> kitaplar = new ArrayList<>();
    private final List<OkumaOturumu> oturumlar = new ArrayList<>();

    public Kitaplik(List<Kitap> kitaplar,
                    List<OkumaOturumu> oturumlar) {
        this.kitaplar.addAll(kitaplar);
        this.oturumlar.addAll(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    public void kitapEkle(Kitap kitap) {
        for (Kitap mevcut : kitaplar) {
            if (mevcut.getKitapKodu().equals(kitap.getKitapKodu())) {
                throw new IllegalArgumentException("Bu kitap kodu zaten mevcut.");
            }
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();

        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }

        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> sonuc = new ArrayList<>(kitaplar);
        sonuc.sort(siralama);
        return sonuc;
    }

    public void oturumEkle(String kitapKodu,
                           LocalDate tarih,
                           int okunanSayfa) {

        Kitap secilenKitap = null;

        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(kitapKodu)) {
                secilenKitap = kitap;
                break;
            }
        }

        if (secilenKitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı.");
        }

        if (secilenKitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Biten kitaba oturum eklenemez.");
        }

        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Sayfa sayısı pozitif olmalıdır.");
        }

        int toplam = okunanSayfa;

        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equals(kitapKodu)) {
                toplam += oturum.okunanSayfa();
            }
        }

        if (toplam > secilenKitap.getSayfaSayisi()) {
            throw new IllegalArgumentException("Toplam okunan sayfa kitap sayısını aşamaz.");
        }

        OkumaOturumu yeniOturum =
                new OkumaOturumu(kitapKodu, tarih, okunanSayfa);

        oturumlar.add(yeniOturum);

        secilenKitap.setDurum(
                toplam == secilenKitap.getSayfaSayisi()
                        ? OkumaDurumu.BITTI
                        : OkumaDurumu.OKUNUYOR
        );
    }

    public void kitapSil(String kitapKodu) {
        kitaplar.removeIf(
                kitap -> kitap.getKitapKodu().equals(kitapKodu)
        );

        oturumlar.removeIf(
                oturum -> oturum.kitapKodu().equals(kitapKodu)
        );
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {

        Map<Tur, Integer> sonuc = new HashMap<>();

        for (OkumaOturumu oturum : oturumlar) {
            for (Kitap kitap : kitaplar) {
                if (kitap.getKitapKodu().equals(oturum.kitapKodu())) {
                    sonuc.merge(kitap.getTur(),
                            oturum.okunanSayfa(), Integer::sum);
                    break;
                }
            }
        }

        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {

        Map<String, List<OkumaOturumu>> sonuc = new HashMap<>();

        for (OkumaOturumu oturum : oturumlar) {
            sonuc.computeIfAbsent(
                    oturum.kitapKodu(),
                    kod -> new ArrayList<>()
            ).add(oturum);
        }

        return sonuc;
    }

    public void puanVer(String kitapKodu, int puan) {

        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(kitapKodu)) {

                if (kitap.getDurum() != OkumaDurumu.BITTI) {
                    throw new IllegalStateException("Kitap henüz bitmedi.");
                }

                kitap.setPuan(puan);
                return;
            }
        }

        throw new IllegalArgumentException("Kitap bulunamadı.");
    }
}

