package com.alperen.kitapsatissistemi.config;

import com.alperen.kitapsatissistemi.entity.Kullanici;
import com.alperen.kitapsatissistemi.service.KullaniciService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    @Lazy
    private KullaniciService kullaniciService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<Kullanici> kullaniciOpt = kullaniciService.getKullaniciByEmail(email);
        
        if (kullaniciOpt.isPresent()) {
            Kullanici kullanici = kullaniciOpt.get();
            
            // Role'ü Spring Security formatına çevir (ROLE_ prefix'i ekle)
            String role = kullanici.getRol() != null ? kullanici.getRol().toUpperCase() : "USER";
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
            
            return User.builder()
                    .username(kullanici.getEmail())
                    .password(kullanici.getSifreHash())
                    .authorities(Collections.singletonList(authority))
                    .accountExpired(false)
                    .accountLocked(false)
                    .credentialsExpired(false)
                    .disabled(false)
                    .build();
        } else {
            throw new UsernameNotFoundException("Kullanıcı bulunamadı: " + email);
        }
    }
}
