package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.unishop.model.Client;

import java.math.BigDecimal;

/** Notifie le client de la confirmation de sa commande (Extract Class). */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void envoyerConfirmation(Client client, long commandeId, BigDecimal montantTotal) {
        log.info("EMAIL -> {} <{}> : votre commande #{} est confirmée ({} TND)",
                client.getNom(), client.getEmail(), commandeId, montantTotal);
    }
}
