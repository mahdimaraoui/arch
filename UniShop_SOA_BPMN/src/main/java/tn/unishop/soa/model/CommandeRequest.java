package tn.unishop.soa.model;

import java.util.List;

/** Requete de creation de commande envoyee a l'API REST UniShop (POST /api/commandes). */
public record CommandeRequest(Long clientId, String modePaiement, List<LigneRequest> lignes) {}
