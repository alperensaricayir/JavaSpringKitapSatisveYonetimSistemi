package com.alperen.kitapsatissistemi.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Siparis Entity - .NET C# Siparis sınıfından dönüştürülmüştür
 */
@Entity
@Table(name = "siparisler")
public class Siparis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "siparis_tarihi", nullable = false)
    private LocalDateTime siparisTarihi;
    
    @NotNull(message = "Toplam tutar zorunludur.")
    @Column(name = "toplam_tutar", nullable = false, precision = 18, scale = 2)
    private BigDecimal toplamTutar;
    
    @NotBlank(message = "Durum zorunludur.")
    @Size(max = 50, message = "Durum en fazla 50 karakter olabilir.")
    @Column(name = "durum", length = 50)
    private String durum = "Beklemede";
    
    @NotNull(message = "Kullanıcı zorunludur.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kullanici_id", nullable = false)
    private Kullanici kullanici;
    
    @OneToMany(mappedBy = "siparis", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SiparisDetay> siparisDetaylari = new ArrayList<>();
    
    // Teslimat Adresi Bilgileri
    @Column(name = "teslimat_ad_soyad", length = 100)
    private String teslimatAdSoyad;
    
    @Column(name = "teslimat_telefon", length = 20)
    private String teslimatTelefon;
    
    @Column(name = "teslimat_sehir", length = 50)
    private String teslimatSehir;
    
    @Column(name = "teslimat_ilce", length = 50)
    private String teslimatIlce;
    
    @Column(name = "teslimat_mahalle", length = 100)
    private String teslimatMahalle;
    
    @Column(name = "teslimat_adres_detay", length = 500)
    private String teslimatAdresDetay;
    
    @Column(name = "teslimat_posta_kodu", length = 10)
    private String teslimatPostaKodu;
    
    // Ödeme Bilgileri
    @Column(name = "odeme_yontemi", length = 50)
    private String odemeYontemi; // "Kredi Kartı", "Kapıda Ödeme", "Havale/EFT"
    
    @Column(name = "kart_sahibi_adi", length = 100)
    private String kartSahibiAdi;
    
    @Column(name = "kart_numarasi_son4", length = 4) // Güvenlik için sadece son 4 hane
    private String kartNumarasiSon4;
    
    @Column(name = "odeme_durumu", length = 50)
    private String odemeDurumu = "Beklemede"; // "Beklemede", "Onaylandı", "Başarısız", "İade Edildi"
    
    // Kargo Bilgileri
    @Column(name = "kargo_takip_no", length = 100)
    private String kargoTakipNo;
    
    @Column(name = "kargo_firmasi", length = 100)
    private String kargoFirmasi;
    
    @Column(name = "tahmini_teslimat_tarihi")
    private LocalDateTime tahminiTeslimatTarihi;
    
    @Column(name = "gercek_teslimat_tarihi")
    private LocalDateTime gercekTeslimatTarihi;
    
    // Constructors
    public Siparis() {
        this.siparisTarihi = LocalDateTime.now();
        this.durum = "Beklemede";
    }
    
    public Siparis(Kullanici kullanici, BigDecimal toplamTutar) {
        this();
        this.kullanici = kullanici;
        this.toplamTutar = toplamTutar;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getKullaniciId() {
        return kullanici != null ? kullanici.getId() : null;
    }
    
    public LocalDateTime getSiparisTarihi() {
        return siparisTarihi;
    }
    
    public void setSiparisTarihi(LocalDateTime siparisTarihi) {
        this.siparisTarihi = siparisTarihi;
    }
    
    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }
    
    public void setToplamTutar(BigDecimal toplamTutar) {
        this.toplamTutar = toplamTutar;
    }
    
    public String getDurum() {
        return durum;
    }
    
    public void setDurum(String durum) {
        this.durum = durum;
    }
    
    public Kullanici getKullanici() {
        return kullanici;
    }
    
    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }
    
    public List<SiparisDetay> getSiparisDetaylari() {
        return siparisDetaylari;
    }
    
    public void setSiparisDetaylari(List<SiparisDetay> siparisDetaylari) {
        this.siparisDetaylari = siparisDetaylari;
    }
    
    // Utility methods
    public void addSiparisDetay(SiparisDetay siparisDetay) {
        siparisDetaylari.add(siparisDetay);
        siparisDetay.setSiparis(this);
    }
    
    public void removeSiparisDetay(SiparisDetay siparisDetay) {
        siparisDetaylari.remove(siparisDetay);
        siparisDetay.setSiparis(null);
    }
    
    public boolean isBeklemede() {
        return "Beklemede".equals(this.durum);
    }
    
    public boolean isOnaylandi() {
        return "Onaylandı".equals(this.durum);
    }
    
    public boolean isIptalEdildi() {
        return "İptal Edildi".equals(this.durum);
    }
    
    // Teslimat Adresi Getter/Setter metodları
    public String getTeslimatAdSoyad() {
        return teslimatAdSoyad;
    }
    
    public void setTeslimatAdSoyad(String teslimatAdSoyad) {
        this.teslimatAdSoyad = teslimatAdSoyad;
    }
    
    public String getTeslimatTelefon() {
        return teslimatTelefon;
    }
    
    public void setTeslimatTelefon(String teslimatTelefon) {
        this.teslimatTelefon = teslimatTelefon;
    }
    
    public String getTeslimatSehir() {
        return teslimatSehir;
    }
    
    public void setTeslimatSehir(String teslimatSehir) {
        this.teslimatSehir = teslimatSehir;
    }
    
    public String getTeslimatIlce() {
        return teslimatIlce;
    }
    
    public void setTeslimatIlce(String teslimatIlce) {
        this.teslimatIlce = teslimatIlce;
    }
    
    public String getTeslimatMahalle() {
        return teslimatMahalle;
    }
    
    public void setTeslimatMahalle(String teslimatMahalle) {
        this.teslimatMahalle = teslimatMahalle;
    }
    
    public String getTeslimatAdresDetay() {
        return teslimatAdresDetay;
    }
    
    public void setTeslimatAdresDetay(String teslimatAdresDetay) {
        this.teslimatAdresDetay = teslimatAdresDetay;
    }
    
    public String getTeslimatPostaKodu() {
        return teslimatPostaKodu;
    }
    
    public void setTeslimatPostaKodu(String teslimatPostaKodu) {
        this.teslimatPostaKodu = teslimatPostaKodu;
    }
    
    // Ödeme Bilgileri Getter/Setter metodları
    public String getOdemeYontemi() {
        return odemeYontemi;
    }
    
    public void setOdemeYontemi(String odemeYontemi) {
        this.odemeYontemi = odemeYontemi;
    }
    
    public String getKartSahibiAdi() {
        return kartSahibiAdi;
    }
    
    public void setKartSahibiAdi(String kartSahibiAdi) {
        this.kartSahibiAdi = kartSahibiAdi;
    }
    
    public String getKartNumarasiSon4() {
        return kartNumarasiSon4;
    }
    
    public void setKartNumarasiSon4(String kartNumarasiSon4) {
        this.kartNumarasiSon4 = kartNumarasiSon4;
    }
    
    public String getOdemeDurumu() {
        return odemeDurumu;
    }
    
    public void setOdemeDurumu(String odemeDurumu) {
        this.odemeDurumu = odemeDurumu;
    }
    
    // Kargo Bilgileri Getter/Setter metodları
    public String getKargoTakipNo() {
        return kargoTakipNo;
    }
    
    public void setKargoTakipNo(String kargoTakipNo) {
        this.kargoTakipNo = kargoTakipNo;
    }
    
    public String getKargoFirmasi() {
        return kargoFirmasi;
    }
    
    public void setKargoFirmasi(String kargoFirmasi) {
        this.kargoFirmasi = kargoFirmasi;
    }
    
    public LocalDateTime getTahminiTeslimatTarihi() {
        return tahminiTeslimatTarihi;
    }
    
    public void setTahminiTeslimatTarihi(LocalDateTime tahminiTeslimatTarihi) {
        this.tahminiTeslimatTarihi = tahminiTeslimatTarihi;
    }
    
    public LocalDateTime getGercekTeslimatTarihi() {
        return gercekTeslimatTarihi;
    }
    
    public void setGercekTeslimatTarihi(LocalDateTime gercekTeslimatTarihi) {
        this.gercekTeslimatTarihi = gercekTeslimatTarihi;
    }
    
    // Utility metodları
    public String getTamTeslimatAdresi() {
        if (teslimatAdresDetay == null) return null;
        return String.format("%s, %s, %s/%s", teslimatAdresDetay, teslimatMahalle, teslimatIlce, teslimatSehir);
    }
    
    public boolean isOdemeOnaylandi() {
        return "Onaylandı".equals(this.odemeDurumu);
    }
    
    public boolean isKargoya() {
        return kargoTakipNo != null && !kargoTakipNo.trim().isEmpty();
    }
    
    public boolean isTeslimEdildi() {
        return gercekTeslimatTarihi != null;
    }
    
    @PrePersist
    protected void onCreate() {
        if (siparisTarihi == null) {
            siparisTarihi = LocalDateTime.now();
        }
        if (durum == null || durum.trim().isEmpty()) {
            durum = "Beklemede";
        }
    }
    
    @Override
    public String toString() {
        return "Siparis{" +
                "id=" + id +
                ", kullaniciId=" + getKullaniciId() +
                ", siparisTarihi=" + siparisTarihi +
                ", toplamTutar=" + toplamTutar +
                ", durum='" + durum + '\'' +
                '}';
    }
}
