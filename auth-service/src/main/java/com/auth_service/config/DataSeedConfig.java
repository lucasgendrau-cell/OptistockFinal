package com.auth_service.config;

import com.auth_service.model.Role;
import com.auth_service.model.User;
import com.auth_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cree un compte admin par defaut au premier demarrage si la table est vide,
 * pour pouvoir tester le login sans devoir inserer un utilisateur a la main.
 * <p>
 * Le mot de passe par defaut vient d'une variable d'environnement
 * (ADMIN_SEED_PASSWORD) ; "changeit" n'est qu'un filet de securite pour du
 * dev 100% local. A retirer ou proteger par un profil avant toute mise en
 * ligne, meme de demo.
 */
@Configuration
public class DataSeedConfig {

    @Bean
    public CommandLineRunner seedDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${optistock.seed.admin-password:changeit}") String adminSeedPassword) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@optistock.local");
                admin.setPassword(passwordEncoder.encode(adminSeedPassword));
                admin.setEnabled(true);
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}
