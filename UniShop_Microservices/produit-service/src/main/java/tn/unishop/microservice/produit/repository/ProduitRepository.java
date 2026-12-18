package tn.unishop.microservice.produit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.unishop.microservice.produit.entity.Produit;

/** Repository produit — JDBC/JPA isolé dans le package repository du service. */
@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
}
