package com.store.config;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public BCrypt.Verifyer passwordVerifier() {
        return BCrypt.verifyer();
    }
    
    @Bean
    public BCrypt.Hasher passwordHasher() {
        return BCrypt.withDefaults();
    }
}
