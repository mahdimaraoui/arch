package tn.unishop.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tn.unishop.dto.CommandeResponseDTO;
import tn.unishop.dto.LigneCommandeRequestDTO;
import tn.unishop.dto.ProduitResponseDTO;
import tn.unishop.exception.BusinessException;
import tn.unishop.exception.RequeteInvalideException;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.model.Produit;
import tn.unishop.service.CommandeService;
import tn.unishop.service.ProduitService;

import java.util.List;
import java.util.Objects;

/**
 * Adaptateur Web (JSP) de l'application : les anciens Servlets sont
 * remplaces par des controleurs Spring MVC qui ne contiennent aucune regle
 * metier et delegent tout aux services.
 *
 * Les vues JSP utilisent l'Expression Language : les objets mis en model
 * doivent donc exposer des getters (objets du package model), pas les
 * DTO records.
 */
@Controller
public class PageController {

    private final ProduitService produitService;
    private final CommandeService commandeService;

    public PageController(ProduitService produitService, CommandeService commandeService) {
        this.produitService = produitService;
        this.commandeService = commandeService;
    }

    @GetMapping("/")
    public String accueil() {
        return "redirect:/produits";
    }

    @GetMapping("/produits")
    public String catalogue(Model model) {
        model.addAttribute("produits", toProduits(produitService.findAll(null, null)));
        return "catalogue";
    }

    @GetMapping("/recherche")
    public String recherche(@RequestParam(name = "q", required = false, defaultValue = "") String q,
                            Model model) {
        model.addAttribute("terme", q);
        model.addAttribute("produits", toProduits(produitService.rechercher(q)));
        return "recherche";
    }

    @GetMapping("/produit")
    public String detailProduit(@RequestParam("id") long id, Model model) {
        model.addAttribute("produit", chargerProduit(id));
        return "detailProduit";
    }

    @GetMapping("/commande")
    public String formulaireCommande(@RequestParam("id") long id, Model model) {
        model.addAttribute("produit", chargerProduit(id));
        return "commande";
    }

    @PostMapping("/commande")
    public String soumettreCommande(@Valid @ModelAttribute("formulaire") FormulaireCommande formulaire,
                                    BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            String erreur = bindingResult.getAllErrors().stream()
                    .map(ObjectError::getDefaultMessage)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse("Formulaire invalide.");
            return reafficherFormulaire(formulaire, erreur, model);
        }

        try {
            CommandeResponseDTO commande = commandeService.createPourNouveauClient(
                    formulaire.getNom(),
                    formulaire.getEmail(),
                    formulaire.getModePaiement(),
                    List.of(new LigneCommandeRequestDTO(formulaire.getProduitId(), formulaire.getQuantite())));

            model.addAttribute("commandeId", commande.id());
            model.addAttribute("nomClient", formulaire.getNom().trim());
            return "confirmation";
        } catch (ResourceNotFoundException | StockInsuffisantException
                 | BusinessException | RequeteInvalideException e) {
            return reafficherFormulaire(formulaire, e.getMessage(), model);
        }
    }

    private String reafficherFormulaire(FormulaireCommande formulaire, String erreur, Model model) {
        model.addAttribute("erreur", erreur);
        if (formulaire.getProduitId() != null) {
            try {
                model.addAttribute("produit", toProduit(produitService.findById(formulaire.getProduitId())));
            } catch (ResourceNotFoundException ignored) {
                // Produit inexistant : la vue affiche uniquement le message d'erreur.
            }
        }
        return "commande";
    }

    private Produit chargerProduit(long id) {
        try {
            return toProduit(produitService.findById(id));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /** Convertit les DTO (records) en modèles (getters) pour les vues JSP. */
    private Produit toProduit(ProduitResponseDTO dto) {
        return new Produit(dto.id().intValue(), dto.nom(), dto.description(),
                dto.prix(), dto.categorie(), dto.stock());
    }

    private List<Produit> toProduits(List<ProduitResponseDTO> dtos) {
        return dtos.stream().map(this::toProduit).toList();
    }
}
