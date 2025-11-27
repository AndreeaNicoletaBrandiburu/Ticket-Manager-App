package com.example.ticketmanager.config;

import com.example.ticketmanager.user.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    
    private final UserService userService;
    
    public CustomAuthenticationSuccessHandler(UserService userService) {
        this.userService = userService;
        setDefaultTargetUrl("/tickets");
        setAlwaysUseDefaultTargetUrl(true);
    }
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        // Actualizează lastLoginAt
        userService.onSuccessfulLogin(authentication.getName());
        
        // Continuă cu comportamentul default
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
