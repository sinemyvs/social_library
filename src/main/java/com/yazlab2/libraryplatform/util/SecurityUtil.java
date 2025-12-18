package com.yazlab2.libraryplatform.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Security Context ile ilgili yardımcı metodlar
 * JWT implementasyonu eklendiğinde bu sınıf güncellenecek
 */
public class SecurityUtil {

    /**
     * Security Context'ten kullanıcı ID'sini alır
     * JWT token'dan parse edilen userId'yi döner
     * 
     * @return Kullanıcı ID'si (String formatında)
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        return authentication.getName();
    }

    /**
     * Kullanıcının authenticated olup olmadığını kontrol eder
     * 
     * @return true eğer kullanıcı authenticated ise
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
}

