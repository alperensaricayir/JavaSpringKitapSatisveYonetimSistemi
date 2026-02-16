package com.alperen.kitapsatissistemi.repository;

import com.alperen.kitapsatissistemi.entity.Adres;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * AdresRepository - Adres entity için veritabanı işlemleri
 */
@Repository
public interface AdresRepository extends JpaRepository<Adres, Long> {
    
    /**
     * Kullanıcının tüm adreslerini bulma
     */
    List<Adres> findByKullanici_Id(Long kullaniciId);
    
    /**
     * Kullanıcının varsayılan adresini bulma
     */
    Optional<Adres> findByKullanici_IdAndVarsayilanTrue(Long kullaniciId);
    
    /**
     * Kullanıcının belirli başlıktaki adresini bulma
     */
    Optional<Adres> findByKullanici_IdAndBaslik(Long kullaniciId, String baslik);
    
    /**
     * Şehre göre adresleri bulma
     */
    List<Adres> findBySehir(String sehir);
    
    /**
     * İlçeye göre adresleri bulma
     */
    List<Adres> findByIlce(String ilce);
    
    /**
     * Kullanıcının adres sayısını bulma
     */
    long countByKullanici_Id(Long kullaniciId);
    
    /**
     * Kullanıcının varsayılan adresini sıfırlama
     */
    @Query("UPDATE Adres a SET a.varsayilan = false WHERE a.kullanici.id = :kullaniciId")
    void resetVarsayilanAdres(@Param("kullaniciId") Long kullaniciId);
    
    /**
     * Kullanıcının adreslerini varsayılan önce gelecek şekilde sıralama
     */
    List<Adres> findByKullanici_IdOrderByVarsayilanDescBaslikAsc(Long kullaniciId);
}