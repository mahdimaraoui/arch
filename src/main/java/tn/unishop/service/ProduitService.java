package tn.unishop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.dto.ProduitRequestDTO;
import tn.unishop.dto.ProduitResponseDTO;
import tn.unishop.exception.BusinessException;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.mapper.ProduitMapper;
import tn.unishop.model.Produit;
import tn.unishop.repository.CommandeRepository;
import tn.unishop.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;
    private final ProduitMapper mapper;

    public ProduitService(ProduitRepository produitRepository,
                          CommandeRepository commandeRepository,
                          ProduitMapper mapper) {
        this.produitRepository = produitRepository;
        this.commandeRepository = commandeRepository;
        this.mapper = mapper;
    }

    /**
     * Catalogue filtrable : recherche textuelle (nom ou categorie) prioritaire,
     * puis filtre categorie, sinon catalogue complet.
     */
    @Transactional(readOnly = true)
    public List<ProduitResponseDTO> findAll(String categorie, String recherche) {
        List<Produit> produits;
        if (recherche != null && !recherche.isBlank()) {
            produits = produitRepository.rechercher(recherche);
        } else if (categorie != null && !categorie.isBlank()) {
            produits = produitRepository.findByCategorieIgnoreCase(categorie);
        } else {
            produits = produitRepository.findAll();
        }
        return produits.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProduitResponseDTO> rechercher(String terme) {
        String termeNettoye = terme == null ? "" : terme.trim();
        return produitRepository.rechercher(termeNettoye).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProduitResponseDTO findById(Long id) {
        return mapper.toResponse(getProduit(id));
    }

    @Transactional
    public ProduitResponseDTO create(ProduitRequestDTO dto) {
        validateBusinessRules(dto);
        Produit produit = mapper.toEntity(dto);
        long id = produitRepository.insert(produit);
        produit.setId((int) id);
        return mapper.toResponse(produit);
    }

    @Transactional
    public ProduitResponseDTO update(Long id, ProduitRequestDTO dto) {
        Produit produit = getProduit(id);
        validateBusinessRules(dto);
        mapper.copy(dto, produit);
        produitRepository.update(id, produit);
        return mapper.toResponse(produit);
    }

    @Transactional
    public void delete(Long id) {
        Produit produit = getProduit(id);

        if (commandeRepository.existsLigneByProduitId(id)) {
            throw new BusinessException(
                    "Impossible de supprimer ce produit : il figure dans une commande");
        }

        produitRepository.deleteById(id);
    }

    private void validateBusinessRules(ProduitRequestDTO dto) {
        if (dto.prix() == null || dto.prix().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Le prix doit être supérieur ou égal à 0");
        }
        if (dto.stock() == null || dto.stock() < 0) {
            throw new BusinessException("Le stock doit être supérieur ou égal à 0");
        }
    }

    private Produit getProduit(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produit introuvable avec l'id " + id));
    }
}
