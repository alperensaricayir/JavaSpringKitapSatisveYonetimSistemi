package com.alperen.kitapsatissistemi.dto;

import javax.validation.constraints.*;

/**
 * ProfilDuzenleRequest - Profil düzenleme için DTO sınıfı
 */
public class ProfilDuzenleRequest {
    
    @NotBlank(message = "Ad soyad zorunludur.")
    @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir.")
    private String adSoyad;
    
    @NotBlank(message = "Email zorunludur.")
    @Email(message = "Geçerli bir email adresi giriniz.")
    @Size(max = 100, message = "Email en fazla 100 karakter olabilir.")
    private String email;
    
    // Constructors
    public ProfilDuzenleRequest() {
    }
    
    public ProfilDuzenleRequest(String adSoyad, String email) {
        this.adSoyad = adSoyad;
        this.email = email;
    }
    
    // Getters and Setters
    public String getAdSoyad() {
        return adSoyad;
    }
    
    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    @Override
    public String toString() {
        return "ProfilDuzenleRequest{" +
                "adSoyad='" + adSoyad + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}