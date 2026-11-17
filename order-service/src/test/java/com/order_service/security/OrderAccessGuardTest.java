package com.order_service.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Reprend exactement le scenario IDOR demande dans le cahier :
 * FOURNISSEUR A -> ses propres donnees = OK, FOURNISSEUR A -> donnees
 * d'un autre fournisseur = REFUS.
 */
@ExtendWith(MockitoExtension.class)
class OrderAccessGuardTest {

    private final OrderAccessGuard guard = new OrderAccessGuard();

    @Mock
    private Jwt jwt;

    @Test
    void manager_canAccessAnySupplier() {
        when(jwt.getClaimAsString("role")).thenReturn("MANAGER");

        assertThat(guard.canAccessSupplier(42L, jwt)).isTrue();
    }

    @Test
    void admin_canAccessAnySupplier() {
        when(jwt.getClaimAsString("role")).thenReturn("ADMIN");

        assertThat(guard.canAccessSupplier(42L, jwt)).isTrue();
    }

    @Test
    void fournisseur_canAccessOwnData() {
        when(jwt.getClaimAsString("role")).thenReturn("FOURNISSEUR");
        when(jwt.getClaim("supplierId")).thenReturn(5L);

        assertThat(guard.canAccessSupplier(5L, jwt)).isTrue();
    }

    @Test
    void fournisseur_cannotAccessAnotherSuppliersData() {
        when(jwt.getClaimAsString("role")).thenReturn("FOURNISSEUR");
        when(jwt.getClaim("supplierId")).thenReturn(5L);

        assertThat(guard.canAccessSupplier(999L, jwt)).isFalse();
    }

    @Test
    void fournisseur_withoutSupplierIdClaim_isRefusedEverywhere() {
        when(jwt.getClaimAsString("role")).thenReturn("FOURNISSEUR");
        when(jwt.getClaim("supplierId")).thenReturn(null);

        assertThat(guard.canAccessSupplier(5L, jwt)).isFalse();
    }
}
