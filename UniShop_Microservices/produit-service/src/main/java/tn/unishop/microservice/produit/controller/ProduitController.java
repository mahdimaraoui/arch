package tn.unishop.microservice.produit.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.unishop.microservice.produit.dto.ProduitRequestDTO;
import tn.unishop.microservice.produit.dto.ProduitResponseDTO;
import tn.unishop.microservice.produit.dto.ReservationRequest;
import tn.unishop.microservice.produit.dto.ReservationResponse;
import tn.unishop.microservice.produit.service.ProduitService;
import tn.unishop.microservice.produit.exception.QuantiteInvalideException;
import tn.unishop.microservice.produit.exception.StockInsuffisantException;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public List<ProduitResponseDTO> lister() {
        return produitService.lister();
    }

    @GetMapping("/{id}")
    public ProduitResponseDTO trouver(@PathVariable Long id) {
        return produitService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<ProduitResponseDTO> creer(@Valid @RequestBody ProduitRequestDTO dto) {
        throw new UnsupportedOperationException("creation non exposee dans cette version");
    }

    /** Reservation de stock appelée par commande-service. */
    @PostMapping("/{id}/reserver")
    public ReservationResponse reserver(@PathVariable Long id,
                                        @Valid @RequestBody ReservationRequest req) {
        if (req.quantite() == null || req.quantite() <= 0) {
            throw new QuantiteInvalideException();
        }
        return produitService.reserver(id, req.quantite());
    }
}
