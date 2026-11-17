package com.auth_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * "app_user" et non "user" : USER est un mot reserve en SQL standard / PostgreSQL,
 * l'utiliser comme nom de table non protege cause des erreurs difficiles a
 * diagnostiquer pour un debutant. A expliquer en soutenance si demande.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * Reference LOGIQUE vers l'id d'un Fournisseur dans stock-service.
     * Renseignee uniquement quand role = FOURNISSEUR. Volontairement PAS de
     * relation JPA/FK physique : stock-service et auth-service ont chacun
     * leur propre base (cf. optistock-mcd-mld-mpd.md, section 5).
     */
    private Long fournisseurRefId;
}
