package tn.unishop.soa.model;

import java.math.BigDecimal;

/** Reponse simplifie de l'API UniShop pour une commande creee. */
public record CommandeResponse(Long id, Long clientId, String modePaiement, String statut, BigDecimal total) {}
