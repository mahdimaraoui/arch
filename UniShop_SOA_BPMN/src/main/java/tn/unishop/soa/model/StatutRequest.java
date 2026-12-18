package tn.unishop.soa.model;

/** Requete de changement de statut envoyee a l'API REST UniShop (PATCH /api/commandes/{id}/statut). */
public record StatutRequest(String statut) {}
