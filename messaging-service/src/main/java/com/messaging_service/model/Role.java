package com.messaging_service.model;

/**
 * Copie locale de l'enum Role d'auth-service : chaque microservice a sa
 * propre base/son propre code, pas de classe partagee entre services dans
 * ce projet. A garder synchronisee manuellement si les roles evoluent.
 */
public enum Role {
    EMPLOYE,
    MANAGER,
    ADMIN,
    FOURNISSEUR
}
