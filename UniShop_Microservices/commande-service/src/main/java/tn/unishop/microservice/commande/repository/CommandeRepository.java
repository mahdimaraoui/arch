package tn.unishop.microservice.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.unishop.microservice.commande.entity.Commande;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {
}
