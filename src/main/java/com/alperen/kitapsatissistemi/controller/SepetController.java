package com.alperen.kitapsatissistemi.controller;

import com.alperen.kitapsatissistemi.entity.Kitap;
import com.alperen.kitapsatissistemi.entity.SepetItem;
import com.alperen.kitapsatissistemi.entity.SiparisDetay;
import com.alperen.kitapsatissistemi.entity.Siparis;
import com.alperen.kitapsatissistemi.service.KitapService;
import com.alperen.kitapsatissistemi.service.SiparisService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/sepet")
public class SepetController {

    @Autowired
    private KitapService kitapService;
    
    @Autowired
    private SiparisService siparisService;

    private static final String SEPET_SESSION_KEY = "Sepet";
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Sepetim sayfasını gösterecek metot
    @GetMapping
    public String index(Model model, HttpSession session) {
        List<SepetItem> sepet = getSepetFromSession(session);
        model.addAttribute("sepetItems", sepet);
        return "sepet/index";
    }

    // Sepete ürün ekleme
    @PostMapping("/ekle")
    public String sepeteEkle(@RequestParam int kitapId, 
                           @RequestParam(defaultValue = "1") int adet,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           HttpServletRequest request) {

        try {
            // Kullanıcı giriş kontrolü
            Boolean isLoggedIn = (Boolean) session.getAttribute("IsLoggedIn");
            
            if (isLoggedIn == null || !isLoggedIn) {
                // Kullanıcı giriş yapmamış - giriş sayfasına yönlendir
                redirectAttributes.addFlashAttribute("errorMessage", "Sepete ürün eklemek için önce giriş yapmalısınız! Giriş yaptıktan sonra işleminize devam edebilirsiniz.");
                // Geri dönüş URL'ini sakla
                String returnUrl = request.getHeader("Referer");
                if (returnUrl != null && !returnUrl.isEmpty()) {
                    redirectAttributes.addFlashAttribute("returnUrl", returnUrl);
                    // Ayrıca session'a da kaydedelim (flash attribute'lar bazen kaybolabilir)
                    session.setAttribute("returnUrl", returnUrl);
                }
                return "redirect:/kullanici/login";
            }

            // Kitabı getir
            Optional<Kitap> kitapOpt = kitapService.findById((long) kitapId);
            if (!kitapOpt.isPresent()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Kitap bulunamadı!");
                return "redirect:" + request.getHeader("Referer");
            }

            Kitap kitap = kitapOpt.get();

            // Sepeti session'dan al
            List<SepetItem> sepet = getSepetFromSession(session);

            // Kitap zaten sepette mi kontrol et
            Optional<SepetItem> mevcutItem = sepet.stream()
                    .filter(item -> item.getKitapId() == kitapId)
                    .findFirst();

            if (mevcutItem.isPresent()) {
                // Adetini artır
                mevcutItem.get().setAdet(mevcutItem.get().getAdet() + adet);
            } else {
                // Yeni SepetItem oluştur
                SepetItem yeniItem = new SepetItem(
                        kitapId,
                        kitap.getAd(),
                        kitap.getFiyat(),
                        adet,
                        kitap.getResimUrl()
                );
                sepet.add(yeniItem);
            }

            // Sepeti session'a geri kaydet
            saveSepetToSession(session, sepet);

            redirectAttributes.addFlashAttribute("successMessage", kitap.getAd() + " sepete eklendi!");
            return "redirect:" + request.getHeader("Referer");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sepete eklenirken bir hata oluştu: " + e.getMessage());
            return "redirect:" + request.getHeader("Referer");
        }
    }

    // Sepetteki toplam ürün sayısını dönecek metot (AJAX çağrıları için)
    @GetMapping("/count")
    @ResponseBody
    public int getSepetItemCount(HttpSession session) {
        List<SepetItem> sepet = getSepetFromSession(session);
        return sepet.stream().mapToInt(SepetItem::getAdet).sum();
    }

    // Sepetten ürün silme metodu
    @PostMapping("/sil")
    public String sepettenSil(@RequestParam int kitapId, 
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        List<SepetItem> sepet = getSepetFromSession(session);
        
        Optional<SepetItem> silinecekItem = sepet.stream()
                .filter(item -> item.getKitapId() == kitapId)
                .findFirst();

        if (silinecekItem.isPresent()) {
            sepet.remove(silinecekItem.get());
            saveSepetToSession(session, sepet);
            redirectAttributes.addFlashAttribute("infoMessage", 
                    silinecekItem.get().getKitapAd() + " sepetten kaldırıldı.");
        }
        
        return "redirect:/sepet";
    }

    // Sepetteki ürün adedini güncelleme metodu
    @PostMapping("/adet-guncelle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> adetGuncelle(@RequestParam int kitapId, 
                                                           @RequestParam int adet,
                                                           HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<SepetItem> sepet = getSepetFromSession(session);
            
            Optional<SepetItem> guncellenecekItem = sepet.stream()
                    .filter(item -> item.getKitapId() == kitapId)
                    .findFirst();

            if (guncellenecekItem.isPresent()) {
                // Adet minimum 1 olmalı
                if (adet <= 0) {
                    adet = 1;
                }
                
                guncellenecekItem.get().setAdet(adet);
                saveSepetToSession(session, sepet);
                
                response.put("success", true);
                response.put("message", guncellenecekItem.get().getKitapAd() + " adedi " + adet + " olarak güncellendi.");
                response.put("yeniAdet", adet);
            } else {
                response.put("success", false);
                response.put("message", "Ürün bulunamadı.");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Güncelleme sırasında hata oluştu.");
        }
        
        return ResponseEntity.ok(response);
    }

    // Siparişi Tamamla (GET)
    @GetMapping("/siparis-tamamla")
    public String siparisiTamamla(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        List<SepetItem> sepet = getSepetFromSession(session);
        
        if (sepet.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sepetiniz boş!");
            return "redirect:/sepet";
        }
        
        model.addAttribute("sepetItems", sepet);
        return "sepet/siparis-tamamla";
    }

    // Siparişi Tamamla (POST)
    @PostMapping("/siparis-tamamla")
    public String siparisiTamamlaOnay(@RequestParam String il,
                                     @RequestParam String ilce,
                                     @RequestParam String adres,
                                     @RequestParam(required = false) String postaKodu,
                                     @RequestParam String telefon,
                                     @RequestParam String kartSahibi,
                                     @RequestParam String kartNumarasi,
                                     @RequestParam String sonKullanma,
                                     @RequestParam String cvv,
                                     @RequestParam(required = false) String sozlesme,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        List<SepetItem> sepet = getSepetFromSession(session);
        
        if (sepet.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sepetiniz boş!");
            return "redirect:/sepet";
        }

        // Kullanıcı giriş kontrolü
        Boolean isLoggedIn = (Boolean) session.getAttribute("IsLoggedIn");
        Long kullaniciId = (Long) session.getAttribute("KullaniciId");
        String kullaniciAd = (String) session.getAttribute("KullaniciAd");
        
        // Debug için session bilgilerini logla
        System.out.println("IsLoggedIn: " + isLoggedIn);
        System.out.println("KullaniciId: " + kullaniciId);
        System.out.println("KullaniciAd: " + kullaniciAd);
        
        if (isLoggedIn == null || !isLoggedIn || kullaniciId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sipariş vermek için giriş yapmalısınız!");
            return "redirect:/kullanici/login";
        }

        try {
            // Adres ve ödeme bilgileri ile sipariş oluştur
            Map<String, Object> orderDetails = new HashMap<>();
            orderDetails.put("sepetItems", sepet);
            
            Map<String, String> deliveryAddress = new HashMap<>();
            deliveryAddress.put("il", il);
            deliveryAddress.put("ilce", ilce);
            deliveryAddress.put("detayliAdres", adres);
            deliveryAddress.put("postaKodu", postaKodu != null ? postaKodu : "");
            deliveryAddress.put("telefon", telefon);
            
            Map<String, String> paymentInfo = new HashMap<>();
            paymentInfo.put("odemeYontemi", "Kredi Kartı");
            paymentInfo.put("kartSahibiAdi", kartSahibi);
            // Güvenlik için sadece son 4 hanesi kaydedilir
            String kartNumarasiTemiz = kartNumarasi.replaceAll("\\s+", "");
            String son4Hane = kartNumarasiTemiz.length() >= 4 ? 
                kartNumarasiTemiz.substring(kartNumarasiTemiz.length() - 4) : kartNumarasiTemiz;
            paymentInfo.put("kartSon4Hane", son4Hane);
            
            // Sepet item'larını SiparisDetay listesine dönüştür
            List<SiparisDetay> siparisDetaylari = sepet.stream()
                .map(item -> {
                    SiparisDetay detay = new SiparisDetay();
                    // Kitap ve Siparis null olarak bırakılacak, service'de set edilecek
                    detay.setAdet(item.getAdet());
                    detay.setFiyat(item.getFiyat());
                    return detay;
                })
                .collect(Collectors.toList());
            
            Siparis siparis = siparisService.createSiparisWithAddressAndPayment(
                kullaniciId, siparisDetaylari, 
                deliveryAddress.get("adSoyad"), deliveryAddress.get("telefon"),
                deliveryAddress.get("il"), deliveryAddress.get("ilce"),
                deliveryAddress.get("mahalle"), deliveryAddress.get("detayliAdres"),
                deliveryAddress.get("postaKodu"), paymentInfo.get("odemeYontemi"),
                paymentInfo.get("kartSahibiAdi"), paymentInfo.get("kartSon4Hane"));
            
            // Sepeti temizle
            session.removeAttribute(SEPET_SESSION_KEY);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Siparişiniz başarıyla oluşturuldu! Sipariş No: " + siparis.getId());
            return "redirect:/siparisler";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Sipariş oluşturulurken bir hata oluştu: " + e.getMessage());
            return "redirect:/sepet/siparis-tamamla";
        }
    }

    // Sepet içeriğini Session'dan okuyan yardımcı metot
    private List<SepetItem> getSepetFromSession(HttpSession session) {
        try {
            String sepetJson = (String) session.getAttribute(SEPET_SESSION_KEY);
            if (sepetJson == null || sepetJson.isEmpty()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(sepetJson, new TypeReference<List<SepetItem>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Sepet içeriğini Session'a yazan yardımcı metot
    private void saveSepetToSession(HttpSession session, List<SepetItem> sepet) {
        try {
            String sepetJson = objectMapper.writeValueAsString(sepet);
            session.setAttribute(SEPET_SESSION_KEY, sepetJson);
        } catch (Exception e) {
            // Hata durumunda boş sepet kaydet
            session.setAttribute(SEPET_SESSION_KEY, "[]");
        }
    }
}
