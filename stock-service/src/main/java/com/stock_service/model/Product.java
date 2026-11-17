package com.stock_service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Pas de champ "quantity" ici : la quantite se lit dans Stock (une ligne par
 * couple produit x emplacement). Pas de champ "orderState" non plus : un
 * statut de commande appartient a Commande dans order-service, pas au
 * produit lui-meme (cf. audit Phase 0).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La reference est obligatoire")
    @Column(nullable = false, unique = true)
    private String reference;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Column(nullable = false)
    private String name;

    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @PositiveOrZero(message = "Le prix doit etre positif")
    @Column(nullable = false)
    private BigDecimal price;

    @NotNull(message = "Le seuil minimum est obligatoire")
    @PositiveOrZero(message = "Le seuil minimum doit etre positif")
    @Column(nullable = false)
    private Integer minimumQuantity = 0;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;
}
