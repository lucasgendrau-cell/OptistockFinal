package com.stock_service.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Meme principe que OrderAccessGuard dans order-service (delibrement
 * duplique plutot que partage entre services independants) : MANAGER/ADMIN
 * voient tout, un compte FOURNISSEUR ne peut consulter que SES PROPRES
 * produits/mouvements, via le claim "supplierId" de son propre JWT.
 */
@Component
public class SupplierAccessGuard {

    public boolean canAccessSupplier(Long supplierId, Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (!"FOURNISSEUR".equals(role)) {
            return true;
        }
        Number claimedSupplierId = jwt.getClaim("supplierId");
        return claimedSupplierId != null && supplierId.equals(claimedSupplierId.longValue());
    }
}
