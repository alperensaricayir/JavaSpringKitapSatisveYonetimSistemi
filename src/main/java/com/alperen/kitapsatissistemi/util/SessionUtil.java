package com.alperen.kitapsatissistemi.util;

import com.alperen.kitapsatissistemi.entity.Kullanici;
import com.alperen.kitapsatissistemi.service.KullaniciService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import java.util.Optional;

/**
 * Session yönetimi için utility sınıfı
 * Session kontrollerini standartlaştırır ve kod tekrarını önler
 */
@Component
public class SessionUtil {
    
    @Autowired
    private KullaniciService kullaniciService;
    
    /**
     * Kullanıcının giriş yapıp yapmadığını kontrol eder
     */
    public boolean isUserLoggedIn(HttpSession session) {
        Boolean isLoggedIn = (Boolean) session.getAttribute("IsLoggedIn");
        String kullaniciEmail = (String) session.getAttribute("KullaniciEmail");
        Long kullaniciId = (Long) session.getAttribute("KullaniciId");
        
        return isLoggedIn != null && isLoggedIn && 
               kullaniciEmail != null && 
               kullaniciId != null;
    }
    
    /**
     * Kullanıcının admin olup olmadığını kontrol eder
     */
    public boolean isAdmin(HttpSession session) {
        if (!isUserLoggedIn(session)) {
            return false;
        }
        
        String kullaniciEmail = (String) session.getAttribute("KullaniciEmail");
        String kullaniciRol = (String) session.getAttribute("KullaniciRol");
        
        // Önce session'daki rol bilgisini kontrol et
        if ("Admin".equals(kullaniciRol)) {
            return true;
        }
        
        // Session'da rol bilgisi yoksa veritabanından kontrol et
        try {
            Optional<Kullanici> kullaniciOpt = kullaniciService.getKullaniciByEmail(kullaniciEmail);
            if (kullaniciOpt.isPresent()) {
                Kullanici kullanici = kullaniciOpt.get();
                // Session'ı güncelle
                session.setAttribute("KullaniciRol", kullanici.getRol());
                session.setAttribute("IsAdmin", "Admin".equals(kullanici.getRol()));
                return "Admin".equals(kullanici.getRol());
            }
        } catch (Exception e) {
            // Hata durumunda false döndür
            return false;
        }
        
        return false;
    }
    
    /**
     * Session'dan kullanıcı bilgilerini getirir
     */
    public Kullanici getCurrentUser(HttpSession session) {
        if (!isUserLoggedIn(session)) {
            return null;
        }
        
        String kullaniciEmail = (String) session.getAttribute("KullaniciEmail");
        try {
            Optional<Kullanici> kullaniciOpt = kullaniciService.getKullaniciByEmail(kullaniciEmail);
            return kullaniciOpt.orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Session'dan kullanıcı ID'sini getirir
     */
    public Long getCurrentUserId(HttpSession session) {
        return (Long) session.getAttribute("KullaniciId");
    }
    
    /**
     * Session'dan kullanıcı email'ini getirir
     */
    public String getCurrentUserEmail(HttpSession session) {
        return (String) session.getAttribute("KullaniciEmail");
    }
    
    /**
     * Session'dan kullanıcı adını getirir
     */
    public String getCurrentUserName(HttpSession session) {
        return (String) session.getAttribute("KullaniciAd");
    }
    
    /**
     * Kullanıcı session bilgilerini günceller
     * Login işleminden sonra çağrılmalı
     */
    public void updateUserSession(HttpSession session, Kullanici kullanici) {
        session.setAttribute("KullaniciId", kullanici.getId());
        session.setAttribute("KullaniciEmail", kullanici.getEmail());
        session.setAttribute("KullaniciAd", kullanici.getAdSoyad());
        session.setAttribute("KullaniciRol", kullanici.getRol());
        session.setAttribute("IsLoggedIn", true);
        session.setAttribute("IsAdmin", "Admin".equals(kullanici.getRol()));
    }
    
    /**
     * Session'ı temizler (logout)
     */
    public void clearUserSession(HttpSession session) {
        session.removeAttribute("KullaniciId");
        session.removeAttribute("KullaniciEmail");
        session.removeAttribute("KullaniciAd");
        session.removeAttribute("KullaniciRol");
        session.removeAttribute("IsLoggedIn");
        session.removeAttribute("IsAdmin");
        session.removeAttribute("sepetCount");
    }
    
    /**
     * Admin sayfaları için yetki kontrolü
     * Admin değilse login sayfasına yönlendirir
     */
    public String checkAdminAccess(HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/admin/login";
        }
        return null; // Erişim izni var
    }
    
    /**
     * Kullanıcı sayfaları için giriş kontrolü
     * Giriş yapmamışsa login sayfasına yönlendirir
     */
    public String checkUserAccess(HttpSession session) {
        if (!isUserLoggedIn(session)) {
            return "redirect:/kullanici/login";
        }
        return null; // Erişim izni var
    }
}