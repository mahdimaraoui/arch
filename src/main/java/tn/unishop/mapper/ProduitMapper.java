package tn.unishop.mapper;

import org.springframework.stereotype.Component;
import tn.unishop.dto.ProduitRequestDTO;
import tn.unishop.dto.ProduitResponseDTO;
import tn.unishop.model.Produit;

@Component
public class ProduitMapper {

    public Produit toEntity(ProduitRequestDTO dto) {
        Produit produit = new Produit();
        copy(dto, produit);
        return produit;
    }

    public void copy(ProduitRequestDTO dto, Produit produit) {
        produit.setNom(dto.nom().trim());
        produit.setDescription(dto.description());
        produit.setPrix(dto.prix());
        produit.setCategorie(dto.categorie().trim());
        produit.setStock(dto.stock());
    }

    public ProduitResponseDTO toResponse(Produit produit) {
        return new ProduitResponseDTO(
                (long) produit.getId(),
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getCategorie(),
                produit.getStock());
    }
}
