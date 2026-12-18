package tn.unishop.soa.model;

/** Requete de creation de client envoyee a l'API REST UniShop (POST /api/clients). */
public record ClientRequest(String nom, String email) {}
