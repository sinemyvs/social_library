package com.yazlab2.libraryplatform.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Autowired(required = false)
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        String resetLink = baseUrl + "/reset-password?token=" + resetToken;
        
        // E-posta etkin mi ve mail gönderici mevcut mu kontrol et
        boolean isPlaceholderEmail = fromEmail == null || fromEmail.isEmpty() || 
                                     fromEmail.equals("your-email@gmail.com") || 
                                     fromEmail.contains("YOUR_") ||
                                     fromEmail.contains("your-") ||
                                     fromEmail.contains("YOUR_GMAIL");
        
        if (!emailEnabled || isPlaceholderEmail || mailSender == null) {
            // Geliştirme modu: E-posta göndermek yerine sıfırlama linkini logla
            System.out.println("\n========================================");
            System.out.println("📧 ŞİFRE SIFIRLAMA LİNKİ");
            System.out.println("========================================");
            System.out.println("Email: " + toEmail);
            System.out.println("Reset Link: " + resetLink);
            System.out.println("Token: " + resetToken);
            System.out.println("========================================\n");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Şifre Sıfırlama - Library Platform");
            message.setText("Merhaba,\n\n" +
                    "Şifrenizi sıfırlamak için aşağıdaki linke tıklayın:\n\n" +
                    resetLink + "\n\n" +
                    "Bu link 24 saat geçerlidir.\n\n" +
                    "Eğer bu isteği siz yapmadıysanız, bu e-postayı görmezden gelebilirsiniz.\n\n" +
                    "İyi günler,\n" +
                    "Library Platform Ekibi");
            mailSender.send(message);
        } catch (Exception e) {
            // Hatayı logla ama isteği başarısız yapma
            System.err.println("Email gönderilemedi: " + e.getMessage());
            
            // Kimlik doğrulama hatası mı kontrol et
            if (e.getMessage() != null && e.getMessage().contains("Authentication failed")) {
                System.err.println("\n!!! OUTLOOK AUTHENTICATION HATASI !!!");
                System.err.println("Outlook email göndermek için App Password gerekiyor olabilir.");
                System.err.println("Çözüm:");
                System.err.println("1. https://account.microsoft.com/security adresine gidin");
                System.err.println("2. 'Security' > 'Advanced security options' > 'App passwords'");
                System.err.println("3. Yeni bir App Password oluşturun");
                System.err.println("4. application.properties'de spring.mail.password değerine App Password'ü yazın");
                System.err.println("\nVEYA");
                System.err.println("Geliştirme için email gönderimini kapatıp console'dan linki kopyalayabilirsiniz.");
                System.err.println("app.email.enabled=false yapın.\n");
            }
            
            e.printStackTrace();
            System.out.println("========================================");
            System.out.println("ŞİFRE SIFIRLAMA LİNKİ (Email hatası nedeniyle log'a yazıldı)");
            System.out.println("Email: " + toEmail);
            System.out.println("Reset Link: " + resetLink);
            System.out.println("Token: " + resetToken);
            System.out.println("========================================");
        }
    }

    public void sendWelcomeEmail(String toEmail, String username) {
        boolean isPlaceholderEmail = fromEmail == null || fromEmail.isEmpty() || 
                                     fromEmail.equals("your-email@gmail.com") || 
                                     fromEmail.contains("YOUR_") ||
                                     fromEmail.contains("your-");
        if (!emailEnabled || isPlaceholderEmail || mailSender == null) {
            // Geliştirme modu: E-posta göndermeyi atla
            System.out.println("Hoş geldin emaili gönderilmedi (Geliştirme modu): " + toEmail);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Library Platform'a Hoş Geldiniz!");
            message.setText("Merhaba " + username + ",\n\n" +
                    "Library Platform'a başarıyla kaydoldunuz!\n\n" +
                    "Artık kitaplarınızı ve filmlerinizi takip edebilir, yorum yapabilir ve arkadaşlarınızla paylaşabilirsiniz.\n\n" +
                    "İyi eğlenceler!\n\n" +
                    "Library Platform Ekibi");
            mailSender.send(message);
        } catch (Exception e) {
            // Hatayı logla ama isteği başarısız yapma
            System.err.println("Hoş geldin emaili gönderilemedi: " + e.getMessage());
            e.printStackTrace();
        }
    }
}





