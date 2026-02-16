package com.alperen.kitapsatissistemi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Eski URL'lerden yeni adres yönetimi URL'lerine yönlendirme yapar.
 * /kullanici/adres-ekle  -> /adres/ekle
 * /kullanici/adresler    -> /adres/liste
 */
@Controller
public class LegacyRouteRedirectController {

    @GetMapping("/kullanici/adres-ekle")
    public String redirectAdresEkle() {
        return "redirect:/adres/ekle";
    }

    @GetMapping("/kullanici/adresler")
    public String redirectAdresListe() {
        return "redirect:/adres/liste";
    }
}