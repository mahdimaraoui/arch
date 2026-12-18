package tn.unishop.microservice.produit.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.microservice.produit.dto.ReservationResponse;
import tn.unishop.microservice.produit.dto.ProduitResponseDTO;
import tn.unishop.microservice.produit.entity.Produit;
import tn.unishop.microservice.produit.exception.ProduitIntrouvableException;
import tn.unishop.microservice.produit.exception.QuantiteInvalideException;
import tn.unishop.microservice.produit.exception.StockInsuffisantException;
import tn.unishop.microservice.produit.repository.ProduitRepository;

/** Service métier catalogue : lecture et reservation de stock. */
@Service
public class ProduitService {

    private final ProduitRepository repository;

    public ProduitService(ProduitRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProduitResponseDTO> lister() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProduitResponseDTO trouver(Long id) {
        Produit p = repository.findById(id)
                .orElseThrow(() -> new ProduitIntrouvableException(id));
        return toDto(p);
    }

    /** Reserve une quantité de stock. Échec si stock insuffisant. */
    @Transactional
    public ReservationResponse reserver(Long produitId, Integer quantite) {
        Produit p = repository.findById(produitId)
                .orElseThrow(() -> new ProduitIntrouvableException(produitId));
        if (p.getStock() < quantite) {
            throw new StockInsuffisantException(produitId, p.getStock(), quantite);
        }
        p.setStock(p.getStock() - quantite);
        repository.save(p);
        return new ReservationResponse(p.getId(), quantite, p.getPrix());
    }

    private ProduitResponseDTO toDto(Produit p) {
        return new ProduitResponseDTO(p.getId(), p.getNom(), p.getDescription(),
                p.getPrix(), p.getCategorie(), p.getStock());
    }
}
