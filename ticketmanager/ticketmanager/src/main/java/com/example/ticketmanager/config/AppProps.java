package com.example.ticketmanager.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProps {
  private boolean selfRegistrationEnabled = true;
  private boolean passwordResetEnabled = true;
}

