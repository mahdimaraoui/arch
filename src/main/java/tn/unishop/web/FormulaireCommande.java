package tn.unishop.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Objet de liaison du formulaire JSP de passage de commande. */
public class FormulaireCommande {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 120, message = "Le nom doit contenir au maximum 120 caractères.")
    private String nom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 180, message = "L'adresse e-mail doit contenir au maximum 180 caractères.")
    private String email;

    @NotNull(message = "Le produit est obligatoire.")
    @Positive(message = "Identifiant de produit invalide.")
    private Long produitId;

    @NotNull(message = "La quantité est obligatoire.")
    @Positive(message = "La quantité doit être supérieure à zéro.")
    private Integer quantite;

    @NotBlank(message = "Le mode de paiement est obligatoire.")
    private String modePaiement;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(String modePaiement) {
        this.modePaiement = modePaiement;
    }
}
