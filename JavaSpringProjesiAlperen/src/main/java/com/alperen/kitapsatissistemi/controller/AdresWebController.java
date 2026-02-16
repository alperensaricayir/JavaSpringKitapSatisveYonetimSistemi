package com.alperen.kitapsatissistemi.controller;

import com.alperen.kitapsatissistemi.entity.Adres;
import com.alperen.kitapsatissistemi.entity.Kullanici;
import com.alperen.kitapsatissistemi.service.AdresService;
import com.alperen.kitapsatissistemi.service.KullaniciService;
import com.alperen.kitapsatissistemi.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * AdresWebController - Adres yönetimi web sayfaları için controller
 */
@Controller
@RequestMapping("/adres")
public class AdresWebController {
    
    private final AdresService adresService;
    private final KullaniciService kullaniciService;
    
    @Autowired
    public AdresWebController(AdresService adresService, KullaniciService kullaniciService) {
        this.adresService = adresService;
        this.kullaniciService = kullaniciService;
    }
    
    /**
     * Kullanıcının adres listesi sayfası
     * GET /adres/liste
     */
    @GetMapping("/liste")
    public String adresListesi(Model model, HttpSession session) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        try {
            List<Adres> adresler = adresService.getAdreslerByKullaniciId(kullaniciId);
            model.addAttribute("adresler", adresler);
            
            // Kullanıcı bilgilerini de ekle
            Optional<Kullanici> kullanici = kullaniciService.getKullaniciById(kullaniciId);
            if (kullanici.isPresent()) {
                model.addAttribute("kullanici", kullanici.get());
            }
            
            return "kullanici/adres-listesi";
        } catch (Exception e) {
            model.addAttribute("hata", "Adresler yüklenirken bir hata oluştu: " + e.getMessage());
            return "kullanici/adres-listesi";
        }
    }
    
    /**
     * Yeni adres ekleme sayfası
     * GET /adres/ekle
     */
    @GetMapping("/ekle")
    public String adresEkleForm(Model model, HttpSession session) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        model.addAttribute("adres", new Adres());
        return "kullanici/adres-ekle";
    }
    
    /**
     * Yeni adres ekleme işlemi
     * POST /adres/ekle
     */
    @PostMapping("/ekle")
    public String adresEkle(@Valid @ModelAttribute("adres") Adres adres,
                           BindingResult result,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        if (result.hasErrors()) {
            return "kullanici/adres-ekle";
        }
        
        try {
            Kullanici kullanici = kullaniciService.findById(kullaniciId)
                    .orElseThrow(() -> new BusinessException("Kullanıcı bulunamadı"));
            adres.setKullaniciId(kullaniciId);
            adresService.createAdres(kullanici, adres);
            redirectAttributes.addFlashAttribute("basari", "Adres başarıyla eklendi.");
            return "redirect:/adres/liste";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("hata", e.getMessage());
            return "redirect:/adres/ekle";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Adres eklenirken bir hata oluştu: " + e.getMessage());
            return "redirect:/adres/ekle";
        }
    }
    
    /**
     * Adres düzenleme sayfası
     * GET /adres/duzenle/{id}
     */
    @GetMapping("/duzenle/{id}")
    public String adresDuzenleForm(@PathVariable Long id, Model model, HttpSession session) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        try {
            Optional<Adres> adres = adresService.getAdresById(id);
            if (adres.isPresent() && adres.get().getKullaniciId().equals(kullaniciId)) {
                model.addAttribute("adres", adres.get());
                return "kullanici/adres-duzenle";
            } else {
                model.addAttribute("hata", "Adres bulunamadı veya size ait değil.");
                return "redirect:/adres/liste";
            }
        } catch (Exception e) {
            model.addAttribute("hata", "Adres yüklenirken bir hata oluştu: " + e.getMessage());
            return "redirect:/adres/liste";
        }
    }
    
    /**
     * Adres düzenleme işlemi
     * POST /adres/duzenle/{id}
     */
    @PostMapping("/duzenle/{id}")
    public String adresDuzenle(@PathVariable Long id,
                              @Valid @ModelAttribute("adres") Adres adres,
                              BindingResult result,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        if (result.hasErrors()) {
            return "kullanici/adres-duzenle";
        }
        
        try {
            adres.setKullaniciId(kullaniciId);
            adresService.updateAdres(id, adres);
            redirectAttributes.addFlashAttribute("basari", "Adres başarıyla güncellendi.");
            return "redirect:/adres/liste";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("hata", e.getMessage());
            return "redirect:/adres/duzenle/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Adres güncellenirken bir hata oluştu: " + e.getMessage());
            return "redirect:/adres/duzenle/" + id;
        }
    }
    
    /**
     * Adres silme işlemi
     * POST /adres/sil/{id}
     */
    @PostMapping("/sil/{id}")
    public String adresSil(@PathVariable Long id,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        try {
            // Adresin kullanıcıya ait olup olmadığını kontrol et
            Optional<Adres> adres = adresService.getAdresById(id);
            if (adres.isPresent() && adres.get().getKullaniciId().equals(kullaniciId)) {
                adresService.deleteAdres(id);
                redirectAttributes.addFlashAttribute("basari", "Adres başarıyla silindi.");
            } else {
                redirectAttributes.addFlashAttribute("hata", "Adres bulunamadı veya size ait değil.");
            }
            return "redirect:/adres/liste";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("hata", e.getMessage());
            return "redirect:/adres/liste";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Adres silinirken bir hata oluştu: " + e.getMessage());
            return "redirect:/adres/liste";
        }
    }
    
    /**
     * Varsayılan adres ayarlama işlemi
     * POST /adres/varsayilan/{id}
     */
    @PostMapping("/varsayilan/{id}")
    public String varsayilanAdresAyarla(@PathVariable Long id,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Long kullaniciId = (Long) session.getAttribute("kullaniciId");
        if (kullaniciId == null) {
            return "redirect:/kullanici/giris";
        }
        
        try {
            // Adresin kullanıcıya ait olup olmadığını kontrol et
            Optional<Adres> adres = adresService.getAdresById(id);
            if (adres.isPresent() && adres.get().getKullaniciId().equals(kullaniciId)) {
                adresService.setVarsayilanAdres(kullaniciId, id);
                redirectAttributes.addFlashAttribute("basari", "Varsayılan adres başarıyla ayarlandı.");
            } else {
                redirectAttributes.addFlashAttribute("hata", "Adres bulunamadı veya size ait değil.");
            }
            return "redirect:/adres/liste";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("hata", e.getMessage());
            return "redirect:/adres/liste";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Varsayılan adres ayarlanırken bir hata oluştu: " + e.getMessage());
            return "redirect:/adres/liste";
        }
    }
}