package com.stock_service.config;

import com.stock_service.model.Category;
import com.stock_service.model.Location;
import com.stock_service.model.Movement;
import com.stock_service.model.MovementType;
import com.stock_service.model.Product;
import com.stock_service.model.Stock;
import com.stock_service.model.Supplier;
import com.stock_service.repository.CategoryRepository;
import com.stock_service.repository.LocationRepository;
import com.stock_service.repository.MovementRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.repository.StockRepository;
import com.stock_service.repository.SupplierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Donnees de demonstration inserees UNIQUEMENT si la base est vide (aucune
 * categorie). Permet de tester toutes les pages des le premier lancement.
 * Desactivable : optistock.seed.demo-data=false (a faire en production).
 * <p>
 * Le premier fournisseur cree recoit l'id 1 sur une base neuve : c'est l'id
 * auquel auth-service rattache le compte de demo "fournisseur".
 */
@Configuration
@ConditionalOnProperty(name = "optistock.seed.demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataSeedConfig {

    @Bean
    public CommandLineRunner seedDemoData(CategoryRepository categoryRepository,
                                          SupplierRepository supplierRepository,
                                          LocationRepository locationRepository,
                                          ProductRepository productRepository,
                                          StockRepository stockRepository,
                                          MovementRepository movementRepository) {
        return args -> {
            if (categoryRepository.count() > 0) {
                return;
            }
            Supplier acme = supplierRepository.save(new Supplier(null, "Acme Industrie",
                    "contact@acme-industrie.fr", "05 56 00 00 01", "12 rue des Forges, 33000 Bordeaux"));
            Supplier visto = supplierRepository.save(new Supplier(null, "Visto Fixations",
                    "commandes@visto.fr", "05 49 00 00 02", "4 avenue du Port, 17000 La Rochelle"));

            Category visserie = categoryRepository.save(new Category(null, "Visserie"));
            Category transmission = categoryRepository.save(new Category(null, "Transmission"));
            categoryRepository.save(new Category(null, "Consommables"));

            Location entrepotA = locationRepository.save(new Location(null, "Entrepot A", "Allee 1 - racks bas"));
            Location entrepotB = locationRepository.save(new Location(null, "Entrepot B", "Zone de reception"));
            Location atelier = locationRepository.save(new Location(null, "Atelier", "Bord de ligne de production"));

            Product vis = productRepository.save(new Product(null, "VM8-042", "Vis M8 x 40 inox",
                    "Boite de 100", new BigDecimal("12.50"), 50, visserie, visto));
            Product ecrou = productRepository.save(new Product(null, "EC-M8", "Ecrou M8 inox",
                    "Boite de 200", new BigDecimal("8.90"), 40, visserie, visto));
            Product courroie = productRepository.save(new Product(null, "CB-042", "Courroie B-42",
                    "Courroie trapezoidale", new BigDecimal("24.00"), 10, transmission, acme));
            Product roulement = productRepository.save(new Product(null, "RL-6204", "Roulement 6204-2RS",
                    "Roulement a billes etanche", new BigDecimal("6.75"), 20, transmission, acme));

            // Stock initial trace comme un vrai mouvement d'entree (RG05 : tout stock a une origine).
            Object[][] initial = {
                    {vis, entrepotA, 180}, {vis, atelier, 25}, {ecrou, entrepotA, 60},
                    {courroie, entrepotB, 6}, {roulement, entrepotA, 45}};
            for (Object[] line : initial) {
                Product product = (Product) line[0];
                int quantity = (Integer) line[2];
                stockRepository.save(new Stock(null, quantity, product, (Location) line[1]));
                movementRepository.save(new Movement(null, MovementType.IN, quantity, LocalDateTime.now(),
                        "Stock initial (reprise du tableur)", product, "admin"));
            }
        };
    }
}
