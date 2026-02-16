package com.alperen.kitapsatissistemi.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Adres Entity - Kullanıcı adres bilgileri için
 */
@Entity
@Table(name = "adresler")
public class Adres {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Adres başlığı zorunludur.")
    @Size(max = 100, message = "Adres başlığı en fazla 100 karakter olabilir.")
    @Column(name = "baslik", length = 100, nullable = false)
    private String baslik;
    
    @NotBlank(message = "Ad Soyad zorunludur.")
    @Size(max = 100, message = "Ad Soyad en fazla 100 karakter olabilir.")
    @Column(name = "ad_soyad", length = 100, nullable = false)
    private String adSoyad;
    
    @NotBlank(message = "Telefon zorunludur.")
    @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir.")
    @Column(name = "telefon", length = 20, nullable = false)
    private String telefon;
    
    @NotBlank(message = "Şehir zorunludur.")
    @Size(max = 50, message = "Şehir en fazla 50 karakter olabilir.")
    @Column(name = "sehir", length = 50, nullable = false)
    private String sehir;
    
    @NotBlank(message = "İlçe zorunludur.")
    @Size(max = 50, message = "İlçe en fazla 50 karakter olabilir.")
    @Column(name = "ilce", length = 50, nullable = false)
    private String ilce;
    
    @NotBlank(message = "Mahalle zorunludur.")
    @Size(max = 100, message = "Mahalle en fazla 100 karakter olabilir.")
    @Column(name = "mahalle", length = 100, nullable = false)
    private String mahalle;
    
    @NotBlank(message = "Adres detayı zorunludur.")
    @Size(max = 500, message = "Adres detayı en fazla 500 karakter olabilir.")
    @Column(name = "adres_detay", length = 500, nullable = false)
    private String adresDetay;
    
    @Size(max = 10, message = "Posta kodu en fazla 10 karakter olabilir.")
    @Column(name = "posta_kodu", length = 10)
    private String postaKodu;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kullanici_id", nullable = false)
    private Kullanici kullanici;
    
    @Column(name = "varsayilan")
    private Boolean varsayilan = false;
    
    // Constructors
    public Adres() {}
    
    public Adres(String baslik, String adSoyad, String telefon, String sehir, String ilce, 
                 String mahalle, String adresDetay, Kullanici kullanici) {
        this.baslik = baslik;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
        this.sehir = sehir;
        this.ilce = ilce;
        this.mahalle = mahalle;
        this.adresDetay = adresDetay;
        this.kullanici = kullanici;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getBaslik() {
        return baslik;
    }
    
    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }
    
    public String getAdSoyad() {
        return adSoyad;
    }
    
    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }
    
    public String getTelefon() {
        return telefon;
    }
    
    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
    
    public String getSehir() {
        return sehir;
    }
    
    public void setSehir(String sehir) {
        this.sehir = sehir;
    }
    
    public String getIlce() {
        return ilce;
    }
    
    public void setIlce(String ilce) {
        this.ilce = ilce;
    }
    
    public String getMahalle() {
        return mahalle;
    }
    
    public void setMahalle(String mahalle) {
        this.mahalle = mahalle;
    }
    
    public String getAdresDetay() {
        return adresDetay;
    }
    
    public void setAdresDetay(String adresDetay) {
        this.adresDetay = adresDetay;
    }
    
    public String getPostaKodu() {
        return postaKodu;
    }
    
    public void setPostaKodu(String postaKodu) {
        this.postaKodu = postaKodu;
    }
    
    public Kullanici getKullanici() {
        return kullanici;
    }
    
    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }
    
    public Long getKullaniciId() {
        return kullanici != null ? kullanici.getId() : null;
    }
    
    public void setKullaniciId(Long kullaniciId) {
        if (kullaniciId != null) {
            this.kullanici = new Kullanici();
            this.kullanici.setId(kullaniciId);
        }
    }
    
    public Boolean getVarsayilan() {
        return varsayilan;
    }
    
    public void setVarsayilan(Boolean varsayilan) {
        this.varsayilan = varsayilan;
    }
    
    public String getTamAdres() {
        return String.format("%s, %s, %s/%s", adresDetay, mahalle, ilce, sehir);
    }
    
    @Override
    public String toString() {
        return "Adres{" +
                "id=" + id +
                ", baslik='" + baslik + '\'' +
                ", adSoyad='" + adSoyad + '\'' +
                ", sehir='" + sehir + '\'' +
                ", ilce='" + ilce + '\'' +
                ", varsayilan=" + varsayilan +
                '}';
    }
}