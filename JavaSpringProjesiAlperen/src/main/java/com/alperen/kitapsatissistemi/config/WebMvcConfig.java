package com.alperen.kitapsatissistemi.config;

import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC Konfigürasyonu
 * Özel hata sayfaları için yönlendirmeleri yapılandırır
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Özel hata sayfaları için view controller'lar ekle
        registry.addViewController("/error/400").setViewName("error/400");
        registry.addViewController("/error/401").setViewName("error/401");
        registry.addViewController("/error/403").setViewName("error/403");
        registry.addViewController("/error/404").setViewName("error/404");
        registry.addViewController("/error/429").setViewName("error/429");
        registry.addViewController("/error/500").setViewName("error/500");
    }

    @Bean
    public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> containerCustomizer() {
        return factory -> {
            // HTTP durum kodlarını özel hata sayfalarına yönlendir
            factory.addErrorPages(
                new ErrorPage(HttpStatus.BAD_REQUEST, "/error/400"),
                new ErrorPage(HttpStatus.UNAUTHORIZED, "/error/401"),
                new ErrorPage(HttpStatus.FORBIDDEN, "/error/403"),
                new ErrorPage(HttpStatus.NOT_FOUND, "/error/404"),
                new ErrorPage(HttpStatus.TOO_MANY_REQUESTS, "/error/429"),
                new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/error/500"),
                new ErrorPage("/error/500") // Diğer tüm hatalar için
            );
        };
    }
}