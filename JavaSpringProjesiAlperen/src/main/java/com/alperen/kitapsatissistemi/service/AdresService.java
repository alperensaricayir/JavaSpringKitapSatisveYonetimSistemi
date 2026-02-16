package com.alperen.kitapsatissistemi.service;

import com.alperen.kitapsatissistemi.entity.Adres;
import com.alperen.kitapsatissistemi.entity.Kullanici;
import com.alperen.kitapsatissistemi.repository.AdresRepository;
import com.alperen.kitapsatissistemi.repository.KullaniciRepository;
import com.alperen.kitapsatissistemi.exception.EntityNotFoundBusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * AdresService - Adres işlemleri için servis sınıfı
 */
@Service
@Transactional
public class AdresService {
    
    private final AdresRepository adresRepository;
    private final KullaniciRepository kullaniciRepository;
    
    @Autowired
    public AdresService(AdresRepository adresRepository, KullaniciRepository kullaniciRepository) {
        this.adresRepository = adresRepository;
        this.kullaniciRepository = kullaniciRepository;
    }
    
    /**
     * Yeni adres oluşturma
     */
    public Adres createAdres(Kullanici kullanici, Adres adres) {
        
        adres.setKullanici(kullanici);
        
        // Eğer bu kullanıcının ilk adresi ise varsayılan yap
        if (adresRepository.countByKullanici_Id(kullanici.getId()) == 0) {
            adres.setVarsayilan(true);
        }
        
        // Eğer varsayılan olarak işaretlenmişse, diğer adresleri varsayılan olmaktan çıkar
        if (Boolean.TRUE.equals(adres.getVarsayilan())) {
            adresRepository.resetVarsayilanAdres(kullanici.getId());
        }
        
        return adresRepository.save(adres);
    }
    
    /**
     * Adres güncelleme
     */
    public Adres updateAdres(Long adresId, Adres adresDetaylari) {
        Adres mevcutAdres = adresRepository.findById(adresId)
                .orElseThrow(() -> new EntityNotFoundBusinessException("Adres bulunamadı: " + adresId));
        
        mevcutAdres.setBaslik(adresDetaylari.getBaslik());
        mevcutAdres.setAdSoyad(adresDetaylari.getAdSoyad());
        mevcutAdres.setTelefon(adresDetaylari.getTelefon());
        mevcutAdres.setSehir(adresDetaylari.getSehir());
        mevcutAdres.setIlce(adresDetaylari.getIlce());
        mevcutAdres.setMahalle(adresDetaylari.getMahalle());
        mevcutAdres.setAdresDetay(adresDetaylari.getAdresDetay());
        mevcutAdres.setPostaKodu(adresDetaylari.getPostaKodu());
        
        // Eğer varsayılan olarak işaretlenmişse, diğer adresleri varsayılan olmaktan çıkar
        if (Boolean.TRUE.equals(adresDetaylari.getVarsayilan()) && 
            !Boolean.TRUE.equals(mevcutAdres.getVarsayilan())) {
            adresRepository.resetVarsayilanAdres(mevcutAdres.getKullanici().getId());
            mevcutAdres.setVarsayilan(true);
        } else if (Boolean.FALSE.equals(adresDetaylari.getVarsayilan())) {
            mevcutAdres.setVarsayilan(false);
        }
        
        return adresRepository.save(mevcutAdres);
    }
    
    /**
     * Adres silme
     */
    public void deleteAdres(Long adresId) {
        Adres adres = adresRepository.findById(adresId)
                .orElseThrow(() -> new EntityNotFoundBusinessException("Adres bulunamadı: " + adresId));
        
        adresRepository.delete(adres);
    }
    
    /**
     * ID ile adres bulma
     */
    @Transactional(readOnly = true)
    public Optional<Adres> getAdresById(Long adresId) {
        return adresRepository.findById(adresId);
    }
    
    /**
     * Kullanıcının tüm adreslerini getirme
     */
    @Transactional(readOnly = true)
    public List<Adres> getAdreslerByKullaniciId(Long kullaniciId) {
        return adresRepository.findByKullanici_IdOrderByVarsayilanDescBaslikAsc(kullaniciId);
    }
    
    /**
     * Kullanıcının varsayılan adresini getirme
     */
    @Transactional(readOnly = true)
    public Optional<Adres> getVarsayilanAdres(Long kullaniciId) {
        return adresRepository.findByKullanici_IdAndVarsayilanTrue(kullaniciId);
    }
    
    /**
     * Varsayılan adres belirleme
     */
    public Adres setVarsayilanAdres(Long kullaniciId, Long adresId) {
        Adres adres = adresRepository.findById(adresId)
                .orElseThrow(() -> new EntityNotFoundBusinessException("Adres bulunamadı: " + adresId));
        
        if (!adres.getKullanici().getId().equals(kullaniciId)) {
            throw new RuntimeException("Bu adres size ait değil");
        }
        
        // Diğer adresleri varsayılan olmaktan çıkar
        adresRepository.resetVarsayilanAdres(kullaniciId);
        
        // Bu adresi varsayılan yap
        adres.setVarsayilan(true);
        return adresRepository.save(adres);
    }
    
    /**
     * Şehre göre adres arama
     */
    @Transactional(readOnly = true)
    public List<Adres> getAdreslerBySehir(String sehir) {
        return adresRepository.findBySehir(sehir);
    }
    
    /**
     * Kullanıcının adres sayısını getirme
     */
    @Transactional(readOnly = true)
    public long getAdresSayisi(Long kullaniciId) {
        return adresRepository.countByKullanici_Id(kullaniciId);
    }
}