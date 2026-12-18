package tn.unishop.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.unishop.dto.ProduitRequestDTO;
import tn.unishop.dto.ProduitResponseDTO;
import tn.unishop.service.ProduitService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    /** Catalogue complet, filtrable par categorie ou par recherche textuelle (q). */
    @GetMapping
    public List<ProduitResponseDTO> findAll(
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) String q) {
        return produitService.findAll(categorie, q);
    }

    @GetMapping("/{id}")
    public ProduitResponseDTO findById(@PathVariable Long id) {
        return produitService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ProduitResponseDTO> create(@Valid @RequestBody ProduitRequestDTO dto) {
        ProduitResponseDTO created = produitService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ProduitResponseDTO update(@PathVariable Long id,
                                     @Valid @RequestBody ProduitRequestDTO dto) {
        return produitService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
