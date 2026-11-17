package com.order_service.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Protection IDOR isolee dans sa propre classe (plutot que des methodes
 * privees dans le controller) pour pouvoir la tester unitairement sans
 * charger tout le contexte Spring. Regle : MANAGER/ADMIN passent toujours ;
 * un compte FOURNISSEUR ne peut agir que sur les commandes dont le
 * supplierId correspond au claim "supplierId" de SON PROPRE JWT (pose par
 * auth-service a partir de User.fournisseurRefId).
 */
@Component
public class OrderAccessGuard {

    public boolean canAccessSupplier(Long supplierId, Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (!"FOURNISSEUR".equals(role)) {
            return true;
        }
        Number claimedSupplierId = jwt.getClaim("supplierId");
        return claimedSupplierId != null && supplierId.equals(claimedSupplierId.longValue());
    }
}
