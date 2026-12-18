package tn.unishop.soa.model;

/** Reponse simplifie de l'API UniShop pour un client cree. */
public record ClientResponse(Long id, String nom, String email) {}
