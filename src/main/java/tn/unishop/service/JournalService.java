package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.unishop.model.Client;
import tn.unishop.model.LigneCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Trace l'activite metier d'une commande (Extract Class). */
@Service
public class JournalService {

    private static final Logger log = LoggerFactory.getLogger(JournalService.class);

    public void journaliser(Client client, List<LigneCommande> lignes,
                            String modePaiement, BigDecimal montantTotal) {
        log.info("LOG -> commande de {} <{}> : {} ligne(s), mode {}, total {} TND, le {}",
                client.getNom(), client.getEmail(), lignes.size(),
                modePaiement, montantTotal, LocalDateTime.now());
    }
}
