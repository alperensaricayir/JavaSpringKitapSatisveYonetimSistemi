package com.alperen.kitapsatissistemi.controller;

import com.alperen.kitapsatissistemi.entity.Adres;
import com.alperen.kitapsatissistemi.entity.Kullanici;
import com.alperen.kitapsatissistemi.service.AdresService;
import com.alperen.kitapsatissistemi.service.KullaniciService;
import com.alperen.kitapsatissistemi.exception.EntityNotFoundBusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * AdresController - Adres işlemleri için REST API
 */
@RestController
@RequestMapping("/api/adresler")
@CrossOrigin(origins = "*")
public class AdresController {
    
    private final AdresService adresService;
    private final KullaniciService kullaniciService;
    
    @Autowired
    public AdresController(AdresService adresService, KullaniciService kullaniciService) {
        this.adresService = adresService;
        this.kullaniciService = kullaniciService;
    }
    
    /**
     * Kullanıcının tüm adreslerini getirme
     * GET /api/adresler/kullanici/{kullaniciId}
     */
    @GetMapping("/kullanici/{kullaniciId}")
    public ResponseEntity<List<Adres>> getAdreslerByKullaniciId(@PathVariable Long kullaniciId) {
        try {
            List<Adres> adresler = adresService.getAdreslerByKullaniciId(kullaniciId);
            return ResponseEntity.ok(adresler);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * ID ile adres getirme
     * GET /api/adresler/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Adres> getAdresById(@PathVariable Long id) {
        try {
            Optional<Adres> adres = adresService.getAdresById(id);
            return adres.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Kullanıcının varsayılan adresini getirme
     * GET /api/adresler/kullanici/{kullaniciId}/varsayilan
     */
    @GetMapping("/kullanici/{kullaniciId}/varsayilan")
    public ResponseEntity<Adres> getVarsayilanAdres(@PathVariable Long kullaniciId) {
        try {
            Optional<Adres> adres = adresService.getVarsayilanAdres(kullaniciId);
            return adres.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Yeni adres oluşturma
     * POST /api/adresler/kullanici/{kullaniciId}
     */
    @PostMapping("/kullanici/{kullaniciId}")
    public ResponseEntity<?> createAdres(@PathVariable Long kullaniciId, 
                                        @Valid @RequestBody Adres adres) {
        try {
            Kullanici kullanici = kullaniciService.findById(kullaniciId)
                    .orElseThrow(() -> new EntityNotFoundBusinessException("Kullanıcı", kullaniciId));
            Adres yeniAdres = adresService.createAdres(kullanici, adres);
            return ResponseEntity.status(HttpStatus.CREATED).body(yeniAdres);
        } catch (EntityNotFoundBusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Adres oluşturulurken bir hata oluştu");
        }
    }
    
    /**
     * Adres güncelleme
     * PUT /api/adresler/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAdres(@PathVariable Long id, 
                                        @Valid @RequestBody Adres adresDetaylari) {
        try {
            Adres guncelAdres = adresService.updateAdres(id, adresDetaylari);
            return ResponseEntity.ok(guncelAdres);
        } catch (EntityNotFoundBusinessException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Adres güncellenirken bir hata oluştu");
        }
    }
    
    /**
     * Adres silme
     * DELETE /api/adresler/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAdres(@PathVariable Long id) {
        try {
            adresService.deleteAdres(id);
            return ResponseEntity.ok().body("Adres başarıyla silindi");
        } catch (EntityNotFoundBusinessException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Adres silinirken bir hata oluştu");
        }
    }
    
    /**
     * Varsayılan adres belirleme
     * PUT /api/adresler/{id}/varsayilan
     */
    @PutMapping("/{id}/varsayilan")
    public ResponseEntity<?> setVarsayilanAdres(@PathVariable Long id, 
                                               @RequestParam Long kullaniciId) {
        try {
            Adres adres = adresService.setVarsayilanAdres(kullaniciId, id);
            return ResponseEntity.ok(adres);
        } catch (EntityNotFoundBusinessException e) {
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Varsayılan adres belirlenirken bir hata oluştu");
        }
    }
    
    /**
     * Şehre göre adres arama
     * GET /api/adresler/sehir/{sehir}
     */
    @GetMapping("/sehir/{sehir}")
    public ResponseEntity<List<Adres>> getAdreslerBySehir(@PathVariable String sehir) {
        try {
            List<Adres> adresler = adresService.getAdreslerBySehir(sehir);
            return ResponseEntity.ok(adresler);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Kullanıcının adres sayısını getirme
     * GET /api/adresler/kullanici/{kullaniciId}/count
     */
    @GetMapping("/kullanici/{kullaniciId}/count")
    public ResponseEntity<Long> getAdresSayisi(@PathVariable Long kullaniciId) {
        try {
            long adresSayisi = adresService.getAdresSayisi(kullaniciId);
            return ResponseEntity.ok(adresSayisi);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}