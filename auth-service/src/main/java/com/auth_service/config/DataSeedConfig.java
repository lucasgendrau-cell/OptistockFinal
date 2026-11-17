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
 * <p>
 * Comptes de demonstration (un par role) crees si optistock.seed.demo-users
 * vaut true (defaut en dev) : manager/manager123, employe/employe123,
 * fournisseur/fournisseur123 (rattache au fournisseur id 1).
 */
@Configuration
public class DataSeedConfig {

    @Bean
    public CommandLineRunner seedDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${optistock.seed.admin-password:changeit}") String adminSeedPassword,
            @Value("${optistock.seed.demo-users:true}") boolean seedDemoUsers) {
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
            if (seedDemoUsers) {
                createIfAbsent(userRepository, passwordEncoder, "manager", "manager@optistock.local", "manager123", Role.MANAGER, null);
                createIfAbsent(userRepository, passwordEncoder, "employe", "employe@optistock.local", "employe123", Role.EMPLOYE, null);
                // Rattache au fournisseur id 1 (premier fournisseur de demo cree par stock-service).
                createIfAbsent(userRepository, passwordEncoder, "fournisseur", "fournisseur@optistock.local", "fournisseur123", Role.FOURNISSEUR, 1L);
            }
        };
    }

    private void createIfAbsent(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                String username, String email, String rawPassword, Role role, Long supplierId) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEnabled(true);
        user.setRole(role);
        user.setFournisseurRefId(supplierId);
        userRepository.save(user);
    }
}
