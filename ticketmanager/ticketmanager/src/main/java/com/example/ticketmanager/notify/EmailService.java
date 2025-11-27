package com.example.ticketmanager.notify;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {
  private final JavaMailSender mail;
  private final boolean emailEnabled;
  private final String baseUrl;

  public EmailService(JavaMailSender mail,
                      @Value("${app.email.enabled:true}") boolean emailEnabled,
                      @Value("${app.base-url}") String baseUrl) {
    this.mail = mail;
    this.emailEnabled = emailEnabled;
    this.baseUrl = baseUrl;
  }

  @Async
  public void sendPasswordReset(String to, String token) {
    String link = baseUrl + "/reset-password/" + token;
    String subject = "TicketManager – Resetare parolă";
    String body = """
        Ai solicitat resetarea parolei.
        Deschide linkul (valabil o perioadă limitată): %s
        Dacă nu ai solicitat tu, ignoră acest mesaj.
        """.formatted(link);
    send(to, subject, body);
  }

  @Async
  public void sendTicketClosed(String to, Long ticketId, String title, String description) {
    String subject = "TicketManager – Tichet #" + ticketId + " a fost închis";
    String body = """
        Tichetul tău a fost închis.
        Număr: #%d
        Titlu: %s
        Descriere: %s
        Vezi detalii: %s/tickets/%d
        """.formatted(ticketId, title, description, baseUrl, ticketId);
    send(to, subject, body);
  }

  private void send(String to, String subject, String body) {
    if (!emailEnabled) {
      System.out.printf("[DEV EMAIL] To:%s | Subj:%s | Body:%s%n", to, subject, body);
      return;
    }
    try {
      var msg = new SimpleMailMessage();
      msg.setTo(to);
      msg.setSubject(subject);
      msg.setText(body);
      mail.send(msg);
      System.out.printf("[EMAIL SENT] To:%s | Subj:%s%n", to, subject);
    } catch (Exception e) {
      System.err.printf("[EMAIL ERROR] Failed to send to %s: %s%n", to, e.getMessage());
      // Fallback to dev mode
      System.out.printf("[DEV EMAIL FALLBACK] To:%s | Subj:%s | Body:%s%n", to, subject, body);
    }
  }
}
