package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaiementVirement implements ModePaiement {

    private static final Logger log = LoggerFactory.getLogger(PaiementVirement.class);

    @Override
    public String code() {
        return "VIREMENT";
    }

    @Override
    public void payer(BigDecimal montant) {
        log.info("Paiement par virement : génération des coordonnées bancaires...");
        log.info("Virement en attente de confirmation pour {} TND", montant);
    }
}
